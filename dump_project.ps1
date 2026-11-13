Get-ChildItem -Recurse -Include *.java,*.xml,*.properties,*.yml, *.yaml, *.sql, *.md, Jenkinsfile |
  Where-Object { $_.FullName -notlike "*\target\*" -and $_.FullName -notlike "*\build\*" -and $_.FullName -notlike "*\.git\*" } |
  ForEach-Object { "`n===== $($_.FullName) =====`n"; Get-Content -Raw $_.FullName } |
  Out-File project_all.txt -Encoding default