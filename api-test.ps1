param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Email = "test.user@example.com",
    [string]$Password = "Password123!",
    [string]$FirstName = "Test",
    [string]$LastName = "User",
    [string]$PostgresDbUserId = "1",
    [string]$TeamLeadId = "1",
    [string]$CreatedById = "1",
    [string]$AssigneeId = "1",
    [string]$TaskId = "1",
    [string]$TeamId = "1",
    [string]$ProjectId = "1",
    [string]$CommentId = "1",
    [string]$AttachmentId = "1",
    [string]$NotificationId = "1",
    [string]$SearchTerm = "test"
)

$ErrorActionPreference = "Stop"
$token = $null
$refreshToken = $null
$headers = @{ "Content-Type" = "application/json" }

function Invoke-Api {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][string]$Path,
        [object]$Body = $null,
        [hashtable]$ExtraHeaders = @{}
    )

    $uri = "$BaseUrl$Path"
    $requestHeaders = @{}
    foreach ($k in $headers.Keys) { $requestHeaders[$k] = $headers[$k] }
    foreach ($k in $ExtraHeaders.Keys) { $requestHeaders[$k] = $ExtraHeaders[$k] }

    if ($null -ne $token -and -not $requestHeaders.ContainsKey("Authorization") -and $Path -notmatch '^/auth/(register|login)$') {
        $requestHeaders["Authorization"] = "Bearer $token"
    }

    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Depth 10
        Write-Host "`n[$Method] $uri`n$json" -ForegroundColor Cyan
        return Invoke-RestMethod -Method $Method -Uri $uri -Headers $requestHeaders -Body $json
    }

    Write-Host "`n[$Method] $uri" -ForegroundColor Cyan
    return Invoke-RestMethod -Method $Method -Uri $uri -Headers $requestHeaders
}

function Save-Result {
    param([string]$Label, $Result)
    Write-Host "`n=== $Label ===" -ForegroundColor Green
    $Result | ConvertTo-Json -Depth 10
}

Write-Host "Starting TaskMaster API test flow against $BaseUrl" -ForegroundColor Yellow

# 1) Register
$registerBody = @{
    email = $Email
    password = $Password
    firstName = $FirstName
    lastName = $LastName
}
$registerResult = Invoke-Api -Method POST -Path "/auth/register" -Body $registerBody
Save-Result -Label "Register" -Result $registerResult

# 2) Login
$loginBody = @{
    email = $Email
    password = $Password
}
$loginResult = Invoke-Api -Method POST -Path "/auth/login" -Body $loginBody
$token = $loginResult.accessToken
$refreshToken = $loginResult.refreshToken
Save-Result -Label "Login" -Result $loginResult

# 3) Refresh token
$refreshResult = Invoke-Api -Method POST -Path "/auth/refresh?refreshToken=$refreshToken"
Save-Result -Label "Refresh Token" -Result $refreshResult

# 4) Profile
$userId = $loginResult.user.id
$profileResult = Invoke-Api -Method GET -Path "/users/$userId"
Save-Result -Label "Get Profile" -Result $profileResult

$updateProfileBody = @{
    firstName = "Updated$FirstName"
    lastName = "Updated$LastName"
    profilePictureUrl = "https://example.com/profile.png"
}
$updateProfileResult = Invoke-Api -Method PUT -Path "/users/$userId" -Body $updateProfileBody
Save-Result -Label "Update Profile" -Result $updateProfileResult

# 5) Password change
Invoke-Api -Method POST -Path "/users/$userId/change-password?oldPassword=$Password&newPassword=Password456!" | Out-Null
Write-Host "`n=== Change Password ===`nDone" -ForegroundColor Green

# use new password for remaining auth calls if needed
$Password = "Password456!"

# 6) Create Team
$teamBody = @{
    name = "TaskMaster Team"
    description = "Team created from API test script"
}
$teamResult = Invoke-Api -Method POST -Path "/teams?teamLeadId=$TeamLeadId" -Body $teamBody
Save-Result -Label "Create Team" -Result $teamResult
$teamId = if ($teamResult.id) { $teamResult.id } else { $TeamId }

# 7) Get Teams / Search
Save-Result -Label "List Teams" -Result (Invoke-Api -Method GET -Path "/teams")
Save-Result -Label "Teams By User" -Result (Invoke-Api -Method GET -Path "/teams/user/$userId")
Save-Result -Label "Search Teams" -Result (Invoke-Api -Method GET -Path "/teams/search?q=$SearchTerm")

# 8) Add Team Member
Invoke-Api -Method POST -Path "/teams/$teamId/members?userId=$userId&role=MEMBER" | Out-Null
Write-Host "`n=== Add Team Member ===`nDone" -ForegroundColor Green

# 9) Create Project
$projectBody = @{
    name = "TaskMaster Project"
    description = "Project created from API test script"
    teamId = [int]$teamId
    startDate = "2026-07-29"
    endDate = "2026-12-31"
    status = "PLANNING"
}
$projectResult = Invoke-Api -Method POST -Path "/projects?createdById=$CreatedById" -Body $projectBody
Save-Result -Label "Create Project" -Result $projectResult
$projectId = if ($projectResult.id) { $projectResult.id } else { $ProjectId }

Save-Result -Label "List Projects" -Result (Invoke-Api -Method GET -Path "/projects")
Save-Result -Label "Projects By Team" -Result (Invoke-Api -Method GET -Path "/projects/team/$teamId")
Save-Result -Label "Search Projects" -Result (Invoke-Api -Method GET -Path "/projects/search?q=$SearchTerm")

# 10) Create Task
$taskBody = @{
    title = "Initial Task"
    description = "Task created from API test script"
    projectId = [int]$projectId
    teamId = [int]$teamId
    assignedToId = [int]$AssigneeId
    createdByUserId = [int]$userId
    priority = "HIGH"
    status = "TODO"
    dueDate = "2026-08-15T18:00:00"
    tags = "api,test"
}
$taskResult = Invoke-Api -Method POST -Path "/tasks?createdById=$userId" -Body $taskBody
Save-Result -Label "Create Task" -Result $taskResult
$taskId = if ($taskResult.id) { $taskResult.id } else { $TaskId }

Save-Result -Label "Get Task" -Result (Invoke-Api -Method GET -Path "/tasks/$taskId")
Save-Result -Label "List Tasks By Assignee" -Result (Invoke-Api -Method GET -Path "/tasks/assigned/$userId")
Save-Result -Label "Tasks By Project" -Result (Invoke-Api -Method GET -Path "/tasks/project/$projectId")
Save-Result -Label "Tasks By Team" -Result (Invoke-Api -Method GET -Path "/tasks/team/$teamId")
Save-Result -Label "Search Tasks" -Result (Invoke-Api -Method GET -Path "/tasks/search?q=$SearchTerm")
Save-Result -Label "Filter Tasks By Status" -Result (Invoke-Api -Method GET -Path "/tasks?status=TODO")
Save-Result -Label "Filter Tasks By Priority" -Result (Invoke-Api -Method GET -Path "/tasks?priority=HIGH")

Save-Result -Label "Update Task" -Result (Invoke-Api -Method PUT -Path "/tasks/$taskId" -Body @{ title = "Updated Task"; description = "Updated description" })
Save-Result -Label "Update Task Status" -Result (Invoke-Api -Method PUT -Path "/tasks/$taskId/status?status=IN_PROGRESS")
Save-Result -Label "Assign Task" -Result (Invoke-Api -Method PUT -Path "/tasks/$taskId/assign?assigneeId=$AssigneeId")

# 11) Comments
$commentResult = Invoke-Api -Method POST -Path "/tasks/$taskId/comments?userId=$userId" -Body @{ content = "Test comment from script" }
Save-Result -Label "Add Comment" -Result $commentResult
$commentId = if ($commentResult.id) { $commentResult.id } else { $CommentId }
Save-Result -Label "Get Task Comments" -Result (Invoke-Api -Method GET -Path "/tasks/$taskId/comments")
Save-Result -Label "Update Comment" -Result (Invoke-Api -Method PUT -Path "/comments/$commentId" -Body @{ content = "Updated comment from script" })
Invoke-Api -Method DELETE -Path "/comments/$commentId" | Out-Null
Write-Host "`n=== Delete Comment ===`nDone" -ForegroundColor Green

# 12) Attachments
# For upload, edit $SampleFile below or pass your own file path.
$SampleFile = Join-Path $PSScriptRoot "sample-upload.txt"
if (-not (Test-Path $SampleFile)) {
    Set-Content -Path $SampleFile -Value "TaskMaster attachment sample" -Encoding UTF8
}
$uploadUri = "$BaseUrl/tasks/$taskId/attachments?userId=$userId"
Write-Host "`n[POST] $uploadUri (multipart/form-data)" -ForegroundColor Cyan
$multipart = @{ file = Get-Item $SampleFile }
$attachmentResult = Invoke-RestMethod -Method POST -Uri $uploadUri -Headers @{ Authorization = "Bearer $token" } -Form $multipart
Save-Result -Label "Upload Attachment" -Result $attachmentResult
$attachmentId = if ($attachmentResult.id) { $attachmentResult.id } else { $AttachmentId }
Save-Result -Label "List Attachments" -Result (Invoke-Api -Method GET -Path "/tasks/$taskId/attachments")
Save-Result -Label "Get Attachment" -Result (Invoke-Api -Method GET -Path "/attachments/$attachmentId")
Invoke-Api -Method DELETE -Path "/attachments/$attachmentId" | Out-Null
Write-Host "`n=== Delete Attachment ===`nDone" -ForegroundColor Green

# 13) Notifications
Save-Result -Label "Notifications" -Result (Invoke-Api -Method GET -Path "/notifications/user/$userId")
Save-Result -Label "Unread Notifications" -Result (Invoke-Api -Method GET -Path "/notifications/user/$userId/unread")
Save-Result -Label "Unread Count" -Result (Invoke-Api -Method GET -Path "/notifications/user/$userId/count")
Save-Result -Label "Mark Notification Read" -Result (Invoke-Api -Method PUT -Path "/notifications/$NotificationId/read")
Invoke-Api -Method PUT -Path "/notifications/user/$userId/read-all" | Out-Null
Write-Host "`n=== Mark All Notifications Read ===`nDone" -ForegroundColor Green

# 14) AI helpers
Save-Result -Label "Generate Description" -Result (Invoke-Api -Method POST -Path "/ai/generate-description?input=Build%20a%20release%20dashboard")
Save-Result -Label "Summarize" -Result (Invoke-Api -Method POST -Path "/ai/summarize?text=This%20is%20a%20long%20task%20description%20that%20needs%20summarization.")

# 15) Logout
Invoke-Api -Method POST -Path "/auth/logout" | Out-Null
Write-Host "`n=== Logout ===`nDone" -ForegroundColor Green

Write-Host "`nAll API calls completed." -ForegroundColor Yellow
