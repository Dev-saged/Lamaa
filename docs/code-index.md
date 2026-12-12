# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 85 ملفاً · 8881 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: FastEntrySheets.kt 951 · ScoreboardScreen.kt 799 · SettingsScreen.kt 428 · LammaRepository.kt 356 · InteractiveComponents.kt 352 · SessionSetupScreen.kt 300 · TarneebEngine.kt 294 · PlayingCardVisuals.kt 285

### ./
- CLAUDE.md (44)
- README.md (65)
- build.gradle.kts (8)
- settings.gradle.kts (17)
- version.json (5)
### .github/workflows/
- apply-to-all-repos.yml (106)
- build.yml (141)
- new-project.yml (95)
- repomap.yml (41)
- unpack-zip.yml (79)
### app/
- build.gradle.kts (125)
### app/src/main/
- AndroidManifest.xml (39)
### app/src/main/java/com/lamma/app/
- AppContainer.kt (21): AppContainer
- LammaApplication.kt (14): LammaApplication
- MainActivity.kt (68): MainActivity
### app/src/main/java/com/lamma/app/audio/
- LammaAudioManager.kt (156): SoundEffect, LammaAudioManager
### app/src/main/java/com/lamma/app/data/backup/
- BackupManager.kt (56): LammaBackupPayload, BackupManager
### app/src/main/java/com/lamma/app/data/local/
- LammaDatabase.kt (58): LammaDatabase
### app/src/main/java/com/lamma/app/data/local/dao/
- Daos.kt (101): PlayerDao, SessionDao, RoundDao, AuditLogDao
### app/src/main/java/com/lamma/app/data/local/entity/
- Entities.kt (97): PlayerEntity, SessionEntity, RoundEntity, AuditLogEntity
### app/src/main/java/com/lamma/app/data/preferences/
- UserPreferencesRepository.kt (90): ThemePreset, UserSettings, UserPreferencesRepository
### app/src/main/java/com/lamma/app/data/repository/
- LammaRepository.kt (356): PlayerStatsSummary, HeadToHeadSummary, PartnershipStatsSummary, GameStatsSummary, FullStatisticsReport, LammaRepository
### app/src/main/java/com/lamma/app/domain/commentary/
- PalestinianCommentaryEngine.kt (154): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (294): TarneebEngine
- TrixEngine.kt (282): TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (207): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (227): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +2
- FastEntrySheets.kt (951): FastRoundEntrySheet
- InteractiveComponents.kt (352): Modifier.bouncyClickable, DockNavItem, FloatingLuxuryNavBar, UniformSegmentedControl, AnimatedScoreText, ThemeSwatchCard, UpdateAvailableDialog
- PlayingCardVisuals.kt (285): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip, PlayingCardHeroHeader
### app/src/main/java/com/lamma/app/ui/screens/
- HomeScreen.kt (211): HomeScreen
- ScoreboardScreen.kt (799): ScoreboardScreen
- SessionSetupScreen.kt (300): SessionSetupScreen
- SessionsScreen.kt (138): SessionsScreen
- SettingsScreen.kt (428): SettingsScreen
- StatsScreen.kt (241): StatsScreen
### app/src/main/java/com/lamma/app/ui/theme/
- Theme.kt (198): LammaExtendedColors, LammaTheme
### app/src/main/java/com/lamma/app/update/
- UpdateManager.kt (167): GitHubReleaseAsset, GitHubReleaseResponse, AppUpdateInfo, UpdateVersionParser, UpdateManager
### app/src/main/res/drawable/
- ic_add.xml (11)
- ic_back.xml (11)
- ic_backup.xml (11)
- ic_cards.xml (11)
- ic_check.xml (11)
- ic_club.xml (11)
- ic_crown.xml (11)
- ic_delete.xml (11)
- ic_diamond.xml (11)
- ic_double.xml (11)
- ic_edit.xml (11)
- ic_finish.xml (11)
- ic_heart.xml (11)
- ic_history.xml (11)
- ic_launcher_background.xml (18)
- ic_launcher_foreground.xml (33)
- ic_play.xml (11)
- ic_players.xml (11)
- ic_redo.xml (11)
- ic_restore.xml (11)
- ic_settings.xml (11)
- ic_sound_off.xml (11)
- ic_sound_on.xml (11)
- ic_spade.xml (11)
- ic_spark.xml (11)
- ic_stats.xml (11)
- ic_trophy.xml (11)
- ic_undo.xml (11)
- ic_update.xml (11)
- ic_warning.xml (11)
### app/src/main/res/mipmap-anydpi-v26/
- ic_launcher.xml (6)
- ic_launcher_round.xml (6)
### app/src/main/res/values/
- strings.xml (208)
- themes.xml (9)
### app/src/main/res/values-ar/
- strings.xml (208)
### app/src/main/res/xml/
- file_paths.xml (5)
- locales_config.xml (6)
### app/src/test/java/com/lamma/app/domain/
- PalestinianCommentaryTest.kt (37): PalestinianCommentaryTest
- PalestinianFeaturesTest.kt (58): PalestinianFeaturesTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- repo-map.md (17)
### scripts/
- generate_palestinian_voices.py (123): synth_one, main
### tools/
- repomap.py (146): files, symbols, build, main
<!-- repomap:auto:end -->
