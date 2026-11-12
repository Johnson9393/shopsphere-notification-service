# Notification service

The notification service sends the order email. It is a Python service and listens on port 8006. It consumes order events and sends mail through Amazon SES.

## Where it sits

```mermaid
flowchart LR
  order[order-service] --> mq[Amazon MQ]
  mq --> note[notification-service:8006]
  note --> ses[Amazon SES]
```

1. The order service publishes an order event to Amazon MQ.
2. This service consumes the event.
3. It sends the confirmation through SES. The pod's IAM role is allowed to send mail. The service does not store the order. Aurora already has it.
4. The gateway can also reach port 8006 for a health check.

## How this service is released

The service repository holds the code, the Dockerfile, and the Helm chart. GitHub Actions is CI only.

1. A pull request runs secret scanning, tests, Helm lint, and an image build. Trivy scans that image. The image is not pushed.
2. A merge to `main` builds again, scans again, and pushes one tag to the dev ECR repository `dev-shopsphere-notification-service`.
3. The same workflow updates only `notification-service/values/dev.yaml` in [shopsphere-gitops](https://github.com/Johnson9393/shopsphere-gitops). The write uses a short-lived GitHub App token.
4. Argo CD in the dev cluster sees the new tag and syncs. QA, UAT, pre-prod, and prod do not change until a pull request in the GitOps repository copies that tag into the value file for that environment.
5. `@Johnson9393/qa-team` owns the QA and UAT value files. `@Johnson9393/release-team` owns pre-prod and prod. Prod does not sync itself. A person presses Sync in Argo CD.

The chart runs at least two replicas, spreads them across Availability Zones, keeps one pod available during a voluntary disruption, and scales up to six replicas when CPU stays above 70 percent.

Dev, QA, and UAT pull from the non-prod account registry. Pre-prod and prod value files name the registry in the prod account. The platform repository is [shopsphere-infra](https://github.com/Johnson9393/shopsphere-infra).

## Service reference

Email notification microservice with RabbitMQ consumer and AWS SES integration built with Python and Flask.

## Features

- RabbitMQ consumer listening to order events
- AWS SES email sending
- Order confirmation emails with HTML templates
- Async email processing
- Automatic retry for failed emails

## Technology Stack

- Python 3.11+, Flask, Pika (RabbitMQ), Boto3 (AWS SES)

## Email Templates

- Order confirmation with order details table
- Professional HTML email formatting
- Plain text fallback

## Environment Variables

See `.env.example` for configuration.

## AWS SES Setup

1. Verify sender email in AWS SES console
2. If in sandbox mode, also verify recipient emails
3. Create IAM user with SES send permissions
4. Add credentials to `.env`

## Running Locally

```bash
pip install -r requirements.txt
python app.py
```

Service runs on port 8006 and automatically consumes RabbitMQ messages.
