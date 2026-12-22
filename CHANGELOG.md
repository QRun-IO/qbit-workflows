# Changelog

All notable changes to QBit Workflows will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed
- `qqq-middleware-api` is no longer an optional dependency: the qbit needs it at runtime startup, so consumers now receive it transitively.
- `qqq-frontend-material-dashboard` is now optional instead of leaking onto the runtime classpath of Next UI apps. The form adjusters and field rules this qbit adds for the legacy Material Dashboard UI are applied only when that module is present (`MaterialDashboardSupport.isAvailable()`), and `WorkflowsQBitProducer.produce()` falls back to `LinkageError`-tolerant subpackage scanning so `FormAdjusterInterface` classes do not fail producer discovery when the optional module is absent.

### Added
- Comprehensive README documentation following QQQ sub repo standards
- Standard GitHub files (LICENSE, CHANGELOG, CONTRIBUTING, SECURITY, CODE_OF_CONDUCT)
- Proper project structure and documentation

### Changed
- Build 0.114.0-RC.5 locally with QQQ 4.3.0-RC.1 and `qbit-build-parent` 3.0.0-RC.1. Keep Gitea publishing disabled.
- Report unsupported workflow assertion types explicitly. Keep the icon converter as a standalone tool under `tools/icon-converter` outside the Maven source roots.
- Retain the ColdTrack rights notice on `MakeBase64MUIIcon`. The utility is no longer on the library classpath. Review rights before distributing its source.
- Updated README to follow QQQ framework standards
- Improved project documentation and structure
- Enhanced GitHub repository setup

## [0.30.0-SNAPSHOT] - 2024-01-XX

### Added
- Initial QBit implementation for user role permissions
- Database schema for users, roles, and permissions
- Java classes for User, Role, Permission, UserRole, and RolePermission
- Integration with QQQ Backend Core framework
- H2 database support for testing
- JUnit 5 test framework integration
- AssertJ assertions for testing
- Checkstyle configuration for code quality

### Changed
- Initial public release of QBit User Role Permissions
- Established QBit development standards
- Created modular architecture for permission management

---

## 📚 For Detailed Information

**📖 [Complete Documentation Wiki](https://github.com/Kingsrook/qqq/wiki)** - Start here for comprehensive guides
- **[🏠 Home](https://github.com/Kingsrook/qqq/wiki/Home)** - Project overview and quick start
- **[🚀 Release Flow](https://github.com/Kingsrook/qqq/wiki/Release-Flow)** - Detailed release process
- **[🏷️ Changelog & Tagging](https://github.com/Kingsrook/qqq/wiki/Changelog-and-Tagging)** - Commit conventions and release notes
- **[🔧 Developer Onboarding](https://github.com/Kingsrook/qqq/wiki/Developer-Onboarding)** - Setup and contribution guide

## 🔄 Version Compatibility

QBit User Role Permissions follows semantic versioning:
- **MAJOR** versions may contain breaking changes
- **MINOR** versions add new functionality (backward compatible)
- **PATCH** versions contain bug fixes (backward compatible)

For detailed compatibility information, see [QQQ Compatibility Matrix](https://github.com/Kingsrook/qqq/wiki/Compatibility-Matrix).

---

**Thank you for using QBit User Role Permissions!** 🚀
