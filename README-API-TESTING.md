# API Testing Assets

This project currently runs without the `/api/v1` prefix.

Use these assets to test all major functionality:

- PowerShell script: [api-test.ps1](api-test.ps1)
- Postman collection: [TaskMaster.postman_collection.json](TaskMaster.postman_collection.json)

## Base URL

- `http://localhost:8080`

## Notes

- The script performs a full flow: register, login, refresh, profile, teams, projects, tasks, comments, attachments, notifications, AI helpers, and logout.
- The Postman collection uses `{{baseUrl}}` and other variables so you can import it directly and set values in one place.
- For attachment upload in Postman, select a file in the request body form-data row for `file`.
