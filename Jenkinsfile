pipeline {
    agent any
    //git 凭证
    def git_auth = "1dfbd968-48a6-455a-ae73-366cfe72daf6"
    //git url
    def git_url = "http://192.168.1.101:9090/root/skydss-back.git"

    stages {

        stage('拉取代码') {
            steps {

            checkout scmGit(branches: [[name: "*/${branch}"]], extensions: [], userRemoteConfigs: [[credentialsId: "${git_auth}", url: "${git_url}"]])

            }

        }

        stage('代码审查') {
            steps {
                def scannerHome = tool 'sonar-scanner'
                withSonarQubeEnv('sonarqube') {
                        sh """

                        ${scannerHome}/bin/sonar-scanner
                        """
                        }
            }
        }
        stage('编译，打包微服务') {
             steps {
                sh """
                         cd ..
                         mvn -f skydss-back clean package
                """
             }
        }
        stage('传送工程到102服务器') {
             steps {
             sshPublisher(publishers: [sshPublisherDesc(configName: '102-host', transfers: [sshTransfer(cleanRemote: false, excludes: '', execCommand: '''source /etc/profile
             nohup java -jar /root/temp/skydss*.jar --server.port=8081 >/root/temp/mylog.log 2>&1 &''', execTimeout: 120000, flatten: false, makeEmptyDirs: false, noDefaultExcludes: false, patternSeparator: '[, ]+', remoteDirectory: '/temp', remoteDirectorySDF: false, removePrefix: '/skydss/target', sourceFiles: '**/skydss*.jar')], usePromotionTimestamp: false, useWorkspaceInPromotion: false, verbose: false)])
             }
        }


    }

}

