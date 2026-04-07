$ErrorActionPreference = "Stop"

$projectDir = "C:\Users\sudha\OneDrive\Documents\AI resume screening system\java-backend"
$tomcatWebapps = "C:\apache-tomcat-9.0.73\apache-tomcat-9.0.73\apache-tomcat-9.0.73\webapps"
$warPath = Join-Path $projectDir "target\resume-screening.war"

Set-Location $projectDir
mvn clean package

if (!(Test-Path $warPath)) {
    throw "WAR file not found: $warPath"
}

Copy-Item $warPath (Join-Path $tomcatWebapps "resume-screening.war") -Force
Write-Host "WAR copied to Tomcat webapps successfully."
