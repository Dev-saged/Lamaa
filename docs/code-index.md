# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 114 ملفاً · 13296 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: FastEntrySheets.kt 1280 · lines.json 893 · ScoreboardScreen.kt 775 · StatsScreen.kt 507 · SettingsScreen.kt 498 · LammaRepository.kt 383 · 1.json 376 · SessionSetupScreen.kt 369

### ./
- CLAUDE.md (59)
- README.md (65)
- build.gradle.kts (8)
- settings.gradle.kts (17)
- version.json (5)
### .github/workflows/
- apply-to-all-repos.yml (106)
- build.yml (127)
- new-project.yml (95)
- repomap.yml (41)
- unpack-zip.yml (79)
- voice-pack.yml (70)
### app/
- build.gradle.kts (125)
### app/schemas/com.lamma.app.data.local.LammaDatabase/
- 1.json (376)
### app/src/main/
- AndroidManifest.xml (50)
### app/src/main/java/com/lamma/app/
- AppContainer.kt (29): AppContainer
- LammaApplication.kt (14): LammaApplication
- MainActivity.kt (66): MainActivity
### app/src/main/java/com/lamma/app/audio/
- LammaAudioManager.kt (172): SoundEffect, LammaAudioManager
- VoicePackInstaller.kt (64): VoicePackInstaller
- VoicePackManager.kt (175): VoicePackState, VoicePackManager
- VoicePackSpec.kt (15): VoicePackSpec
- VoiceRecorderManager.kt (79): VoiceRecorderManager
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
- LammaRepository.kt (383): PlayerStatsSummary, HeadToHeadSummary, PartnershipStatsSummary, GameStatsSummary, FullStatisticsReport, SessionEntity.rules, LammaRepository +1
### app/src/main/java/com/lamma/app/domain/commentary/
- PalestinianCommentaryEngine.kt (333): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, ArabicNameNormalizer, CommentaryPhrase.addressedTo, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (316): TarneebEngine
- TrixEngine.kt (290): TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (235): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (285): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +3
- FastEntrySheets.kt (1280): FastRoundEntrySheet
- Felt.kt (67): Modifier.felt, Emblem
- InteractiveComponents.kt (345): Modifier.bouncyClickable, DockNavItem, FloatingLuxuryNavBar, UniformSegmentedControl, AnimatedScoreText, ThemeSwatchCard, UpdateAvailableDialog
- PlayingCardVisuals.kt (137): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip
- ScoreFormat.kt (14): ltr, latinDigits, number, signed
- SeatTable.kt (140): SeatTable
- ThemePickerSheet.kt (61): ThemePreset.titleRes, ThemePickerSheet
- VoicePackStatus.kt (76): VoicePackStatus
### app/src/main/java/com/lamma/app/ui/motion/
- Haptics.kt (27): Haptics, rememberHaptics
- MotionSpecs.kt (23): MotionSpecs
- PressScale.kt (29): Modifier.pressScale
- ReducedMotion.kt (20): rememberMotionEnabled
- Skeleton.kt (43): Modifier.shimmer
- Staggered.kt (27): Modifier.staggeredEntrance
### app/src/main/java/com/lamma/app/ui/screens/
- HomeScreen.kt (343): GameType.cardSuit, HomeScreen
- ScoreboardScreen.kt (775): ScoreboardScreen
- SessionSetupScreen.kt (369): SessionSetupScreen
- SessionsScreen.kt (196): SessionsScreen
- SettingsScreen.kt (498): SettingsScreen
- StatsScreen.kt (507): StatsScreen
- VoiceStudioSheet.kt (239): VoiceStudioSheet
### app/src/main/java/com/lamma/app/ui/theme/
- Theme.kt (277): LammaExtendedColors, lammaPalette, LammaTheme
### app/src/main/java/com/lamma/app/update/
- UpdateManager.kt (183): GitHubReleaseAsset, GitHubReleaseResponse, AppUpdateInfo, UpdateVersionParser, UpdateManager
### app/src/main/res/drawable/
- ic_add.xml (14)
- ic_back.xml (15)
- ic_backspace.xml (24)
- ic_backup.xml (18)
- ic_cards.xml (27)
- ic_check.xml (14)
- ic_chevron.xml (15)
- ic_clock.xml (24)
- ic_club.xml (11)
- ic_crown.xml (24)
- ic_delete.xml (24)
- ic_diamond.xml (11)
- ic_double.xml (24)
- ic_finish.xml (24)
- ic_globe.xml (24)
- ic_heart.xml (11)
- ic_history.xml (24)
- ic_launcher_background.xml (18)
- ic_launcher_foreground.xml (33)
- ic_mic.xml (24)
- ic_palette.xml (21)
- ic_play.xml (11)
- ic_players.xml (34)
- ic_redo.xml (14)
- ic_restore.xml (18)
- ic_settings.xml (34)
- ic_sound_on.xml (24)
- ic_spade.xml (11)
- ic_spark.xml (18)
- ic_stats.xml (38)
- ic_stop.xml (11)
- ic_trophy.xml (24)
- ic_undo.xml (14)
- ic_update.xml (14)
- ic_warning.xml (27)
### app/src/main/res/mipmap-anydpi-v26/
- ic_launcher.xml (6)
- ic_launcher_round.xml (6)
### app/src/main/res/values/
- colors.xml (5)
- strings.xml (225)
- themes.xml (8)
### app/src/main/res/values-ar/
- strings.xml (225)
### app/src/main/res/xml/
- file_paths.xml (5)
- locales_config.xml (6)
### app/src/test/java/com/lamma/app/audio/
- VoicePackInstallerTest.kt (77): VoicePackInstallerTest
### app/src/test/java/com/lamma/app/data/
- StatisticsTest.kt (69): StatisticsTest
### app/src/test/java/com/lamma/app/domain/
- PalestinianCommentaryTest.kt (78): PalestinianCommentaryTest
- PalestinianFeaturesTest.kt (57): PalestinianFeaturesTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- repo-map.md (50)
### scripts/
- voice_pack.py (169): items, norm, best_prefix, cut_tail, master, generate, assemble
### tools/
- repomap.py (151): files, symbols, build, main
- ui_audit.py (110): kt_files, audit, top, render, main
### voice/
- LICENSES.md (6)
- lines.json (893)
<!-- repomap:auto:end -->
