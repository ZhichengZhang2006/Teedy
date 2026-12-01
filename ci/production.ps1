param([Parameter(Mandatory=$true)][string]$SourceRoot)
. 'C:/Users/Zhingcheng Zhang/Desktop/Software_Engineering/scripts/connect-docker.ps1'
. 'C:/Users/Zhingcheng Zhang/Desktop/Software_Engineering/scripts/build-teedy-production.ps1' -SourceRoot $SourceRoot
$ctxPath=Join-Path $env:WORKSPACE 'docker-context'
New-Item -ItemType Directory -Force -Path "$ctxPath/docs-web/target"|Out-Null
Copy-Item -LiteralPath "$SourceRoot/docs.xml" -Destination "$ctxPath/docs.xml"
Copy-Item -LiteralPath "$SourceRoot/docs-web/target/docs-web-1.12-SNAPSHOT.war" -Destination "$ctxPath/docs-web/target/docs-web-1.12-SNAPSHOT.war"
$jetty='D:/Software_Engineering_Apps/cache/maven/org/eclipse/jetty/jetty-home/11.0.20/jetty-home-11.0.20.tar.gz'
$expected=(Get-Content ($jetty+'.sha1') -Raw).Trim().Split(' ')[0]
if((Get-FileHash $jetty -Algorithm SHA1).Hash.ToLower() -ne $expected.ToLower()){throw 'Jetty checksum mismatch'}
Copy-Item -LiteralPath $jetty -Destination "$ctxPath/jetty-home-11.0.20.tar.gz"
& docker image inspect teedy-course-deps:ubuntu22-java11 *> $null
$dockerfile=if($LASTEXITCODE -eq 0){"$SourceRoot/ci/Dockerfile.cached-base"}else{"$SourceRoot/ci/Dockerfile.teedy"}
& docker build -f $dockerfile -t $env:TEEDY_HUB_IMAGE $ctxPath
if($LASTEXITCODE -ne 0){throw 'Docker build failed'}
& docker push $env:TEEDY_HUB_IMAGE 2>&1|Tee-Object -FilePath "$env:WORKSPACE/ci-teedy-push.log"
if($LASTEXITCODE -ne 0){throw 'Docker push failed'}
& docker tag $env:TEEDY_HUB_IMAGE zhichengzhang2006/teedy-course:242210709240
& docker push zhichengzhang2006/teedy-course:242210709240
if($LASTEXITCODE -ne 0){throw 'Student image alias push failed'}
# Stop only the previous lab container; the named data volume survives replacement.
& docker container inspect teedy-course *> $null
if($LASTEXITCODE -eq 0){& docker rm -f teedy-course|Out-Null}
& docker run -d --name teedy-course --restart unless-stopped --memory 768m -e JAVA_TOOL_OPTIONS=-Xmx512m -p 8888:8080 -v teedy-course-data:/data --health-cmd 'wget -q -O /dev/null http://127.0.0.1:8080/api/app || exit 1' --health-start-period 60s --health-interval 20s $env:TEEDY_HUB_IMAGE
if($LASTEXITCODE -ne 0){throw 'Docker run failed'}
& 'C:/Users/Zhingcheng Zhang/AppData/Local/Programs/Python/Python310/python.exe' "$SourceRoot/ci/deploy-teedy.py"
if($LASTEXITCODE -ne 0){throw 'Teedy deployment verification failed'}
