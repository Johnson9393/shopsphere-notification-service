{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.queueEnv" -}}
- name: RABBITMQ_TLS
  value: "true"
- name: RABBITMQ_HOST
  valueFrom:
    secretKeyRef:
      name: notification-queue
      key: host
- name: RABBITMQ_PORT
  valueFrom:
    secretKeyRef:
      name: notification-queue
      key: port
- name: RABBITMQ_USER
  valueFrom:
    secretKeyRef:
      name: notification-queue
      key: username
- name: RABBITMQ_PASSWORD
  valueFrom:
    secretKeyRef:
      name: notification-queue
      key: password
{{- end }}
