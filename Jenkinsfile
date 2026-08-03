pipeline {
  agent any

  parameters {
    // Default value is false → at 5 AM scheduled run, Jenkins sees this and runs only Smoke
    booleanParam(name: 'RUN_SANITY', defaultValue: false, description: 'Run sanity tests')
  }

  triggers {
    // Cron schedule: run daily at 5 AM with default RUN_SANITY=false
    cron('H 5 * * *')
  }

  stages {
    stage('Smoke') {
      steps {
        echo ">>> Running Smoke tests (always runs)"
        sh 'mvn test -Psmoke'
      }
    }

    stage('Sanity') {
      when {
        // This condition is false at 5 AM → sanity stage is skipped
        expression { params.RUN_SANITY }
      }
      steps {
        echo ">>> Running Sanity tests (only after QA deployment trigger)"
        sh 'mvn test -Psanity'
      }
    }
  }
}
