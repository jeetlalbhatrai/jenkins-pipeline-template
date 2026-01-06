pipeline {
    agent any
 parameters{
    string(name: 'branchName', defaultValue: 'maintest')
 }
    stages {
        stage('Run Job DSL Script') {
            steps {
                // Clone your Job DSL scripts repository
                git branch: branchName, credentialsId: 'jenkins', poll: false, url: 'git@bitbucket.org:junglee_games/jenkins-pipeline-templates.git'

                // Run the Job DSL script
              script {
                output = sh(script: 'ls', returnStdout: true)
                println output
                def WORKSPACE = "${workspace}"
              }
               jobDsl(
                    removedViewAction: 'DELETE',
                    removedConfigFilesAction: 'DELETE',
                    removedJobAction: 'DISABLE',
                    targets: "./seedJob.groovy",
                    additionalParameters: [
                        workspace: env.WORKSPACE,
                        productEnv: "jwr-prod"
                    ]
                )

            }
        }
    }
}