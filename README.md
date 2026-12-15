# Mini_project_5th_sem

Doing the stock management in java
mini_project/
│
├── backend/ # Spring Boot Application
│ ├── pom.xml # Maven dependencies
│ └── src/ # <--- ONLY ONE 'src' FOLDER
│ └── main/
│ ├── java/com/college/stock/ # Java Source Code
│ │ ├── StockApplication.java
│ │ │
│ │ ├── config/
│ │ │ ├── SecurityConfig.java
│ │ │ ├── WebConfig.java
│ │ │ ├── SchedulingConfig.java
│ │ │ └── FileStorageConfig.java
│ │ │
│ │ ├── controller/
│ │ │ ├── AuthController.java
│ │ │ ├── DepartmentController.java
│ │ │ ├── IetwController.java
│ │ │ ├── AdminController.java
│ │ │ ├── DashboardController.java
│ │ │ ├── ReportController.java
│ │ │ ├── BackupController.java
│ │ │ └── NotificationController.java
│ │ │
│ │ ├── dto/
│ │ │ ├── LoginRequest.java
│ │ │ ├── LoginResponse.java
│ │ │ ├── NewRequestDto.java
│ │ │ ├── LineDto.java
│ │ │ ├── ConsolidateRequest.java
│ │ │ ├── DecisionDto.java
│ │ │ ├── AllocationDto.java
│ │ │ ├── ItemDto.java
│ │ │ ├── DashboardDto.java
│ │ │ └── ErrorResponse.java
│ │ │
│ │ ├── entity/
│ │ │ ├── ActivityLog.java
│ │ │ ├── BackupLog.java
│ │ │ ├── Category.java
│ │ │ ├── Department.java
│ │ │ ├── DepartmentInventory.java
│ │ │ ├── DepartmentItemId.java
│ │ │ ├── ImportExportLog.java
│ │ │ ├── Invoice.java
│ │ │ ├── Item.java
│ │ │ ├── LoginHistory.java
│ │ │ ├── Notification.java
│ │ │ ├── PdfExportLog.java
│ │ │ ├── Request.java
│ │ │ ├── RequestItem.java
│ │ │ ├── RequestSource.java
│ │ │ ├── StockBookEntry.java
│ │ │ ├── StockTransaction.java
│ │ │ └── User.java
│ │ │
│ │ ├── enums/
│ │ │ ├── DeletionApprovalStatus.java
│ │ │ ├── ItemStatus.java
│ │ │ ├── RequestStatus.java
│ │ │ ├── Role.java
│ │ │ ├── TxnType.java
│ │ │ ├── UserStatus.java
│ │ │ └── VisibleStatus.java
│ │ │
│ │ ├── exception/
│ │ │ ├── GlobalExceptionHandler.java
│ │ │ ├── InsufficientStockException.java
│ │ │ ├── InvalidRequestStateException.java
│ │ │ └── NotFoundException.java
│ │ │
│ │ ├── repository/
│ │ │ ├── ActivityLogRepository.java
│ │ │ ├── BackupLogRepository.java
│ │ │ ├── CategoryRepository.java
│ │ │ ├── DepartmentInventoryRepository.java
│ │ │ ├── DepartmentRepository.java
│ │ │ ├── ImportExportLogRepository.java
│ │ │ ├── ItemRepository.java
│ │ │ ├── LoginHistoryRepository.java
│ │ │ ├── NotificationRepository.java
│ │ │ ├── PdfExportLogRepository.java
│ │ │ ├── RequestItemRepository.java
│ │ │ ├── RequestRepository.java
│ │ │ ├── RequestSourceRepository.java
│ │ │ ├── StockBookRepository.java
│ │ │ ├── StockTransactionRepository.java
│ │ │ └── UserRepository.java
│ │ │
│ │ ├── security/
│ │ │ ├── CurrentUser.java
│ │ │ ├── CustomUserDetailsService.java
│ │ │ └── LoginAttemptService.java
│ │ │
│ │ ├── service/
│ │ │ ├── AllocationService.java
│ │ │ ├── ApprovalService.java
│ │ │ ├── AuditService.java
│ │ │ ├── AuthService.java
│ │ │ ├── BackupService.java
│ │ │ ├── CategoryService.java
│ │ │ ├── ConsolidationService.java
│ │ │ ├── DashboardService.java
│ │ │ ├── FileStorageService.java
│ │ │ ├── ItemService.java
│ │ │ ├── NotificationService.java
│ │ │ ├── ReportService.java
│ │ │ ├── RequestService.java
│ │ │ ├── StockService.java
│ │ │ └── UserService.java
│ │ │
│ │ └── util/
│ │ ├── AllocationUtil.java
│ │ ├── ExcelExporter.java
│ │ ├── ItemCodeGenerator.java
│ │ ├── PdfExporter.java
│ │ ├── RequestNoGenerator.java
│ │ ├── RequestStateMachine.java
│ │ └── TransactionNoGenerator.java
│ │
│ └── resources/ # <--- RESOURCES BRANCH (Sibling to 'java')
│ ├── application.yml # Spring Boot config
│ └── db/
│ └── migration/
│ └── V1\_\_init.sql # Flyway DB script
│
│
└── frontend/ # React Application
├── package.json
├── vite.config.js
├── index.html
└── src/ # React Source Code
├── main.jsx
├── App.jsx
│
├── api/
│ ├── axios.js
│ ├── authApi.js
│ ├── itemApi.js
│ ├── requestApi.js
│ └── reportApi.js
│
├── context/
│ ├── AuthContext.jsx
│ └── ToastContext.jsx
│
├── components/
│ ├── Layout.jsx
│ ├── Sidebar.jsx
│ ├── Navbar.jsx
│ ├── ProtectedRoute.jsx
│ ├── StatusBadge.jsx
│ ├── StockBadge.jsx
│ └── ConfirmModal.jsx
│
└── pages/
├── Login.jsx
├── Profile.jsx
├── Notifications.jsx
│
├── department/
│ ├── NewRequest.jsx
│ ├── History.jsx
│ └── Inventory.jsx
│
├── ietw/
│ ├── Items.jsx
│ ├── Categories.jsx
│ ├── Transactions.jsx
│ ├── Consolidate.jsx
│ ├── Allocate.jsx
│ └── Reports.jsx
│
└── admin/
├── Items.jsx
├── Categories.jsx
├── ApprovalDesk.jsx
├── Reports.jsx
├── Users.jsx
├── Logs.jsx
└── Backup.jsx
