# TP4 - Verifie la chaine complete : batch REST, Feign, GraphQL, DataLoader, gateway.
$ErrorActionPreference = "Continue"
function Section($t) { Write-Host "`n=== $t ===" -ForegroundColor Cyan }

Section "Eureka : services enregistres"
(Invoke-RestMethod http://localhost:8761/eureka/apps -Headers @{Accept="application/json"}).applications.application |
    ForEach-Object { "{0,-18} {1} instance(s)" -f $_.name, @($_.instance).Count }

Section "1. Endpoint BATCH produits (TP4 section 6)"
Invoke-RestMethod -Method Post http://localhost:8080/produits/batch `
    -ContentType "application/json" -Body '[1,2,5]' | Format-Table id, name, price, stock

Section "2. Creation de commande -> appel batch Feign vers ProductService"
$cmd = Invoke-RestMethod -Method Post http://localhost:8083/orders -ContentType "application/json" `
    -Body '{"customerId":1,"items":[{"productId":1,"quantity":3},{"productId":4,"quantity":1}]}'
$cmd | ConvertTo-Json -Depth 4

Section "3. Commande refusee (stock insuffisant)"
try { Invoke-RestMethod -Method Post http://localhost:8083/orders -ContentType "application/json" `
    -Body '{"customerId":1,"items":[{"productId":4,"quantity":99999}]}' }
catch { ($_.ErrorDetails.Message) }

Section "4. GraphQL : commandes + produits enrichis en UNE requete (anti N+1)"
$q = @{ query = 'query { orders { id status totalAmount items { quantity unitPrice product { id name price } } } }' } | ConvertTo-Json
(Invoke-RestMethod -Method Post http://localhost:8084/graphql -ContentType "application/json" -Body $q) |
    ConvertTo-Json -Depth 8

Section "5. GraphQL via la gateway (port 9999)"
(Invoke-RestMethod -Method Post http://localhost:9999/graphql -ContentType "application/json" `
    -Body (@{ query = 'query { products { id name price } }' } | ConvertTo-Json)) | ConvertTo-Json -Depth 5

Section "6. Front-ends Thymeleaf via la gateway"
foreach ($u in @("http://localhost:9999/app/products","http://localhost:9999/app/orders")) {
    try { $r = Invoke-WebRequest $u -UseBasicParsing -TimeoutSec 20; "{0,-45} -> HTTP {1} ({2} octets)" -f $u, $r.StatusCode, $r.RawContentLength }
    catch { "{0,-45} -> KO {1}" -f $u, $_.Exception.Message }
}
