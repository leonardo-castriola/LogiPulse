param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
$remessasUrl = "$($BaseUrl.TrimEnd('/'))/api/v1/remessas"
$alertasUrl = "$($BaseUrl.TrimEnd('/'))/api/v1/alertas-sla"

$rotas = @(
    @("São Paulo - SP", "Rio de Janeiro - RJ"),
    @("Curitiba - PR", "Florianópolis - SC"),
    @("Belo Horizonte - MG", "Vitória - ES"),
    @("Porto Alegre - RS", "São Paulo - SP"),
    @("Campinas - SP", "Brasília - DF"),
    @("Salvador - BA", "Recife - PE"),
    @("Fortaleza - CE", "Natal - RN"),
    @("Goiânia - GO", "Cuiabá - MT"),
    @("Ribeirão Preto - SP", "Belo Horizonte - MG"),
    @("Joinville - SC", "Curitiba - PR")
)
$transportadoras = @("LogiExpress", "BrasilCargo", "TransRápido", "VeloLog", "SulExpress")
$now = [DateTimeOffset]::UtcNow

function New-SeedRemessa($codigo, $origem, $destino, $transp, $prazoIso, $statuses) {
    $body = @{
        codigoRastreio = $codigo
        origem         = $origem
        destino        = $destino
        transportadora = $transp
        prazoLimite    = $prazoIso
    } | ConvertTo-Json -Compress
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($body)

    try {
        $created = Invoke-RestMethod -Method Post -Uri $remessasUrl -ContentType "application/json; charset=utf-8" -Body $bytes -TimeoutSec 30
    } catch {
        Write-Host "[skip] $codigo já existe ou falhou: $($_.Exception.Message)" -ForegroundColor Yellow
        return
    }

    foreach ($st in $statuses) {
        $patchBody = (@{ novoStatus = $st } | ConvertTo-Json -Compress)
        Invoke-RestMethod -Method Patch -Uri "$remessasUrl/$($created.id)/status" -ContentType "application/json; charset=utf-8" -Body $patchBody -TimeoutSec 30 | Out-Null
    }
    Write-Host "[ok] $codigo -> $($statuses[-1])" -ForegroundColor Green
}

Write-Host "Populando 30 remessas em $BaseUrl ..."

# 25 remessas NO_PRAZO (prazo > 24h)
for ($i = 1; $i -le 25; $i++) {
    $rota = $rotas[($i - 1) % $rotas.Count]
    $transp = $transportadoras[($i - 1) % $transportadoras.Count]
    $codigo = "LP-NP{0:D4}" -f $i
    $prazo = $now.AddDays(3 + ($i % 7)).ToString("yyyy-MM-ddTHH:mm:ssZ")
    New-SeedRemessa $codigo $rota[0] $rota[1] $transp $prazo @("COLETADA")
}

# 3 remessas EM_RISCO (prazo <= 24h)
$horasRisco = @(8, 14, 20)
for ($i = 1; $i -le 3; $i++) {
    $rota = $rotas[($i + 2) % $rotas.Count]
    $transp = $transportadoras[$i % $transportadoras.Count]
    $codigo = "LP-RS{0:D4}" -f $i
    $prazo = $now.AddHours($horasRisco[$i - 1]).ToString("yyyy-MM-ddTHH:mm:ssZ")
    New-SeedRemessa $codigo $rota[0] $rota[1] $transp $prazo @("COLETADA")
}

# 2 remessas VIOLADAS (COLETADA -> ATRASADA)
for ($i = 1; $i -le 2; $i++) {
    $rota = $rotas[($i + 5) % $rotas.Count]
    $transp = $transportadoras[($i + 1) % $transportadoras.Count]
    $codigo = "LP-VL{0:D4}" -f $i
    $prazo = $now.AddDays(4).ToString("yyyy-MM-ddTHH:mm:ssZ")
    New-SeedRemessa $codigo $rota[0] $rota[1] $transp $prazo @("COLETADA", "ATRASADA")
}

Start-Sleep -Seconds 3
$remessas = Invoke-RestMethod -Uri $remessasUrl -TimeoutSec 30
$alertas = Invoke-RestMethod -Uri $alertasUrl -TimeoutSec 30
$noPrazo = ($alertas | Where-Object { $_.statusSla -eq "NO_PRAZO" }).Count
$emRisco = ($alertas | Where-Object { $_.statusSla -eq "EM_RISCO" }).Count
$violado = ($alertas | Where-Object { $_.statusSla -eq "VIOLADO" }).Count

Write-Host "`nResumo:" -ForegroundColor Cyan
Write-Host "  Remessas cadastradas: $($remessas.Count)"
Write-Host "  Alertas SLA: $($alertas.Count) (NO_PRAZO=$noPrazo, EM_RISCO=$emRisco, VIOLADO=$violado)"
