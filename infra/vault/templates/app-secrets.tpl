{{- with secret "secret/data/ehacademy/jwt" -}}
JWT_SECRET={{ .Data.data.secret }}
{{- end }}

{{- with secret "secret/data/ehacademy/postgres" -}}
DATABASE_URL=postgresql://ehacademy:{{ .Data.data.password }}@pgbouncer-service:5432/ehacademy
{{- end }}

{{- with secret "secret/data/ehacademy/google-play" -}}
GOOGLE_PLAY_KEY={{ .Data.data.service_account_json }}
{{- end }}

{{- with secret "secret/data/ehacademy/fcm" -}}
FCM_SERVER_KEY={{ .Data.data.server_key }}
{{- end }}
