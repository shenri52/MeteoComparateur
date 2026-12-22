# Génère localement le keystore de publication Android de MeteoComparateur.
# Le fichier privé et le Base64 sont créés dans Documents, jamais dans le dépôt Git.
$ErrorActionPreference = "Stop"

$alias = "meteocomparateur-release"
$folder = Join-Path ([Environment]::GetFolderPath("MyDocuments")) "MeteoComparateur-Signing"
$keystore = Join-Path $folder "MeteoComparateur-release.jks"
$base64File = Join-Path $folder "MeteoComparateur-release.base64.txt"
$fingerprintFile = Join-Path $folder "MeteoComparateur-release-fingerprint.txt"

if (Test-Path $keystore) {
    throw "Un keystore existe déjà à cet emplacement. Arrêt : ne jamais écraser une clé existante."
}

$keytool = (Get-Command keytool.exe -ErrorAction SilentlyContinue).Source
if (-not $keytool) {
    $candidates = @(
        (Join-Path $env:ProgramFiles "Android\Android Studio\jbr\bin\keytool.exe"),
        (Join-Path $env:ProgramFiles "Eclipse Adoptium\jdk-17*\bin\keytool.exe"),
        (Join-Path $env:ProgramFiles "Java\jdk-17*\bin\keytool.exe"),
        (Join-Path $env:ProgramFiles "Microsoft\jdk-17*\bin\keytool.exe")
    )
    foreach ($candidate in $candidates) {
        $found = Get-Item $candidate -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($found) { $keytool = $found.FullName; break }
    }
}
if (-not $keytool) {
    throw "keytool.exe introuvable. Installe un JDK 17 ou Android Studio, puis relance ce script."
}

New-Item -ItemType Directory -Force -Path $folder | Out-Null
Write-Host ""
Write-Host "Création du keystore dans : $folder"
Write-Host "Alias : $alias"
Write-Host "Choisis une phrase de passe longue et unique."
Write-Host "Quand keytool demande le mot de passe de la clé, appuie sur ENTRÉE pour réutiliser celui du keystore."
Write-Host "Le mot de passe ne sera ni affiché ni enregistré dans un fichier."
Write-Host ""

& $keytool -genkeypair -v -keystore $keystore -storetype JKS -alias $alias -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=MeteoComparateur, OU=Personal, O=MeteoComparateur, C=FR"
if ($LASTEXITCODE -ne 0 -or -not (Test-Path $keystore)) {
    throw "La génération du keystore a échoué. Aucun fichier ne sera envoyé à GitHub."
}

$bytes = [System.IO.File]::ReadAllBytes($keystore)
$encoded = [Convert]::ToBase64String($bytes)
[System.IO.File]::WriteAllText($base64File, $encoded, [System.Text.Encoding]::ASCII)

Write-Host ""
Write-Host "Vérification du certificat : entre à nouveau le mot de passe du keystore."
& $keytool -list -v -keystore $keystore -storetype JKS -alias $alias 2>&1 | Tee-Object -FilePath $fingerprintFile
if ($LASTEXITCODE -ne 0) {
    Remove-Item $base64File -Force -ErrorAction SilentlyContinue
    throw "La vérification du keystore a échoué."
}

$fingerprintText = Get-Content $fingerprintFile -Raw
if ($fingerprintText -notmatch "SHA256:") {
    throw "L'empreinte SHA-256 n'a pas été trouvée. Ne configure pas encore les Secrets GitHub."
}

Write-Host ""
Write-Host "Keystore créé et vérifié."
Write-Host "Fichier privé : $keystore"
Write-Host "Secret Base64 : $base64File"
Write-Host "Empreinte certificat : $fingerprintFile"
Write-Host ""
Write-Host "IMPORTANT : fais deux sauvegardes hors ligne du fichier JKS et conserve les deux mots de passe dans un gestionnaire sécurisé."
Write-Host "Ne joins jamais le JKS ou son contenu à une issue, une PR, un courriel ou un dépôt Git."
Write-Host "Ne supprime pas l'ancienne application : la migration n'est pas encore activée."
