pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 120, unit: 'MINUTES')
    }
    triggers { pollSCM('H/5 * * * *') }
    environment {
        TEEDY_HUB_IMAGE = "zhichengzhang2006/teedy-course:ci-${BUILD_NUMBER}"
        JAVA_TOOL_OPTIONS = '-Xmx512m'
        APPS_ROOT = 'D:/Software_Engineering_Apps'
        JAVA_HOME = 'C:/Program Files/Java/jdk-17.0.5'
        MAVEN_OPTS = '-Xmx768m -Djava.io.tmpdir=D:/Software_Engineering_Apps/tmp -Duser.home=D:/Software_Engineering_Apps/data/java'
        TEMP = 'D:/Software_Engineering_Apps/tmp'
        TMP = 'D:/Software_Engineering_Apps/tmp'
        NPM_CONFIG_CACHE = 'D:/Software_Engineering_Apps/cache/npm'
        NPM_CONFIG_USERCONFIG = 'D:/Software_Engineering_Apps/data/npmrc'
        TESSDATA_PREFIX = 'D:/Software_Engineering_Apps/tools/Tesseract-OCR/tessdata'
        PATH = "C:/Program Files/Java/jdk-17.0.5/bin;D:/Software_Engineering_Apps/tools/apache-maven-3.9.9/bin;D:/Software_Engineering_Apps/tools/Tesseract-OCR;D:/Software_Engineering_Apps/tools/MediaInfo;D:/Software_Engineering_Apps/tools/ffmpeg/bin;D:/Git/cmd;${env.PATH}"
    }
    stages {
        stage('Checkout from SCM') { steps { checkout scm } }
        stage('Build, unit tests and API docs') {
            steps {
                bat 'mvn -s D:/Software_Engineering_Apps/data/maven-settings.xml -B clean install'
            }
        }
        stage('Quality reports') {
            steps {
                bat 'mvn -s D:/Software_Engineering_Apps/data/maven-settings.xml -B surefire-report:report-only'
                bat 'mvn -s D:/Software_Engineering_Apps/data/maven-settings.xml -B org.apache.maven.plugins:maven-pmd-plugin:3.28.0:pmd'
            }
        }
        stage('Production Docker and Kubernetes') {
            steps {
                dir('production-build') {
                    checkout scm
                    powershell '& ./ci/production.ps1 -SourceRoot (Get-Location).Path'
                }
            }
        }
    }
    post {
        always {
            junit testResults: 'docs-*/target/surefire-reports/TEST-*.xml', allowEmptyResults: false
            archiveArtifacts artifacts: 'docs-*/target/*.jar,docs-*/target/*.war,docs-*/target/site/**,docs-*/target/reports/**,ci-teedy-*.json,ci-teedy-*.log', allowEmptyArchive: false, fingerprint: true
        }
    }
}
