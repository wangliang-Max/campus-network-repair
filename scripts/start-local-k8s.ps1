# Start the G18 environment on Docker Desktop Kubernetes (Windows).
# Usage: powershell -ExecutionPolicy Bypass -File scripts/start-local-k8s.ps1
param(
    [int]$Port = 80
)

$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
Set-Location $repo

$secretPassword = '123456'
$secretJwt = 'campus-repair-jwt-secret-key-2026-please-change'
$ingressManifest = 'https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.15.1/deploy/static/provider/cloud/deploy.yaml'
$metricsManifest = 'https://github.com/kubernetes-sigs/metrics-server/releases/download/v0.9.1/components.yaml'

Write-Host '[1/6] Check Docker Desktop engine'
docker info --format '{{.ServerVersion}}' | Out-Null

Write-Host '[2/6] Switch to docker-desktop context'
kubectl config use-context docker-desktop | Out-Null
kubectl wait --for=condition=Ready node/desktop-control-plane --timeout=180s

Write-Host '[3/6] Namespace, secret, config map, storage'
kubectl apply -f k8s/00-namespace.yaml
kubectl -n enterprise-g18 create secret generic g18-secret `
    --from-literal=DB_PASSWORD=$secretPassword `
    --from-literal=JWT_SECRET=$secretJwt `
    --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/01-configmap.yaml
kubectl apply -f k8s/03-mysql-pv-pvc.yaml
kubectl apply -f k8s/09-db-init-configmap.yaml

Write-Host '[4/6] Workloads'
kubectl apply -f k8s/04-mysql.yaml
kubectl apply -f k8s/05-backend.yaml
kubectl apply -f k8s/06-frontend.yaml
kubectl apply -f k8s/07-ingress.yaml
kubectl apply -f k8s/08-backend-hpa.yaml
kubectl -n enterprise-g18 rollout status deployment/g18-mysql --timeout=300s
kubectl -n enterprise-g18 rollout status deployment/g18-backend --timeout=300s
kubectl -n enterprise-g18 rollout status deployment/g18-frontend --timeout=300s

Write-Host '[5/6] Addons: ingress-nginx and metrics-server'
$hasIngress = kubectl get namespace ingress-nginx --ignore-not-found
if (-not $hasIngress) {
    kubectl apply -f $ingressManifest
}
kubectl -n ingress-nginx rollout status deployment/ingress-nginx-controller --timeout=300s

$hasMetrics = kubectl -n kube-system get deployment metrics-server --ignore-not-found
if (-not $hasMetrics) {
    kubectl apply -f $metricsManifest
    kubectl -n kube-system patch deployment metrics-server --type=json `
        -p='[{"op":"add","path":"/spec/template/spec/containers/0/args/-","value":"--kubelet-insecure-tls"}]'
}
kubectl -n kube-system rollout status deployment/metrics-server --timeout=300s

Write-Host "[6/6] Port-forward ingress controller to localhost:$Port"
Get-CimInstance Win32_Process -Filter "Name='kubectl.exe'" |
    Where-Object { $_.CommandLine -match 'port-forward' -and $_.CommandLine -match 'ingress-nginx' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }

$busy = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
if ($busy) {
    throw "Port $Port is already in use. Stop the process or pass -Port <other port>."
}

$logDir = Join-Path $repo '.local\logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
$pf = Start-Process -FilePath 'kubectl' `
    -ArgumentList '-n', 'ingress-nginx', 'port-forward', 'svc/ingress-nginx-controller', "$Port`:80", '--address', '127.0.0.1' `
    -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $logDir 'ingress-pf.out.log') `
    -RedirectStandardError (Join-Path $logDir 'ingress-pf.err.log') `
    -PassThru

$deadline = (Get-Date).AddSeconds(60)
while ((Get-Date) -lt $deadline) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$Port/" -UseBasicParsing -TimeoutSec 5
        if ($response.StatusCode -eq 200) { break }
    } catch {
        Start-Sleep -Seconds 2
    }
}
if (-not $response -or $response.StatusCode -ne 200) {
    throw "Ingress is not reachable on http://localhost:$Port/. Check .local/logs/ingress-pf.err.log"
}

Write-Host ''
Write-Host "Ready: http://localhost:$Port/  (port-forward PID $($pf.Id))"
kubectl -n enterprise-g18 get pods,svc,hpa,ingress
