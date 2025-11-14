# Script PowerShell pour exécuter les tests unitaires
# Usage: .\run-tests.ps1 [option]
# Options:
#   all      - Exécute tous les tests (par défaut)
#   media    - Exécute uniquement les tests des contrôleurs média
#   coverage - Exécute les tests avec rapport de couverture

param(
    [string]$Option = "all"
)

Write-Host "🧪 Exécution des tests CinéFeel API..." -ForegroundColor Green

switch ($Option.ToLower()) {
    "all" {
        Write-Host "📋 Exécution de tous les tests..." -ForegroundColor Yellow
        mvn test
    }
    "media" {
        Write-Host "🎬 Exécution des tests contrôleurs média..." -ForegroundColor Yellow
        mvn test -Dtest="com.cinefeel.cinefeelapi.media.controllers.*Test"
    }    "coverage" {
        Write-Host "📊 Exécution des tests avec couverture de code..." -ForegroundColor Yellow
        mvn clean test jacoco:report
        if (Test-Path "target\site\jacoco\index.html") {
            Write-Host "✅ Rapport de couverture généré: target\site\jacoco\index.html" -ForegroundColor Green
            Write-Host "🌐 Pour ouvrir le rapport: start target\site\jacoco\index.html" -ForegroundColor Cyan
        }
    }
    default {
        Write-Host "❌ Option non reconnue: $Option" -ForegroundColor Red
        Write-Host "Options disponibles: all, media, coverage" -ForegroundColor Yellow
        exit 1
    }
}

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Tests terminés avec succès!" -ForegroundColor Green
} else {
    Write-Host "❌ Certains tests ont échoué. Consultez les rapports pour plus de détails." -ForegroundColor Red
    Write-Host "📁 Rapports disponibles dans: target\surefire-reports\" -ForegroundColor Yellow
}
