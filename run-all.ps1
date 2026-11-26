# TP4 - Lance les 8 services dans l'ordre des dependances, chacun dans sa fenetre.
$env:JAVA_HOME = [Environment]::GetEnvironmentVariable("JAVA_HOME","Machine")
$root = $PSScriptRoot

function Start-Svc($name, $jar, $waitSeconds, $extraArgs = "") {
    Write-Host "-> $name"
    $cmd = "`$env:JAVA_HOME='$($env:JAVA_HOME)'; Set-Location '$root\$name'; " +
           "& `"$($env:JAVA_HOME)\bin\java.exe`" -jar 'target\$jar' $extraArgs"
    Start-Process powershell -ArgumentList @("-NoExit","-Command",$cmd)
    Start-Sleep -Seconds $waitSeconds
}

Start-Svc "ConfigService"    "ConfigService-0.0.1-SNAPSHOT.jar"    35   # 8888
Start-Svc "DiscoveryService" "DiscoveryService-0.0.1-SNAPSHOT.jar" 35   # 8761
Start-Svc "ProductService"   "ProductService-0.0.1-SNAPSHOT.jar"   25   # 8080
Start-Svc "OrderService"     "OrderService-0.0.1-SNAPSHOT.jar"     25   # 8083
Start-Svc "BffService"       "BffService-0.0.1-SNAPSHOT.jar"       25   # 8084
Start-Svc "ProductFrontend"  "ProductFrontend-0.0.1-SNAPSHOT.jar"  20   # 8085
Start-Svc "OrderFrontend"    "OrderFrontend-0.0.1-SNAPSHOT.jar"    20   # 8086
Start-Svc "ProxyService"     "ProxyService-0.0.1-SNAPSHOT.jar"      0   # 9999

Write-Host ""
Write-Host "Eureka            : http://localhost:8761"
Write-Host "Front produits    : http://localhost:9999/app/products"
Write-Host "Front commandes   : http://localhost:9999/app/orders"
Write-Host "GraphiQL (BFF)    : http://localhost:8084/graphiql"
