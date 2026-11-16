{{- define "app.name" -}}
{{- .Chart.Name }}
{{- end }}

{{- define "app.runtimeEnv" -}}
- name: SERVER_PORT
  value: "8006"
- name: AWS_REGION
  value: {{ .Values.awsRegion | default "us-east-1" | quote }}
- name: KAFKA_ENABLED
  value: "true"
- name: KAFKA_BOOTSTRAP
  valueFrom:
    secretKeyRef:
      name: kafka
      key: bootstrap
- name: GLUE_REGISTRY
  valueFrom:
    secretKeyRef:
      name: kafka
      key: registry
{{- end }}
