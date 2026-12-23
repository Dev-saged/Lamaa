# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 91 ملفاً · 10871 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: FastEntrySheets.kt 1276 · ScoreboardScreen.kt 803 · SettingsScreen.kt 726 · StatsScreen.kt 503 · generate_palestinian_voices.py 473 · LammaRepository.kt 356 · InteractiveComponents.kt 352 · PalestinianCommentaryEngine.kt 330

### ./
- CLAUDE.md (59)
- README.md (65)
- build.gradle.kts (8)
- settings.gradle.kts (17)
- version.json (5)
### .github/workflows/
- apply-to-all-repos.yml (106)
- build.yml (151)
- new-project.yml (95)
- repomap.yml (41)
- unpack-zip.yml (79)
### app/
- build.gradle.kts (125)
### app/src/main/
- AndroidManifest.xml (40)
### app/src/main/java/com/lamma/app/
- AppContainer.kt (23): AppContainer
- LammaApplication.kt (14): LammaApplication
- MainActivity.kt (68): MainActivity
### app/src/main/java/com/lamma/app/audio/
- LammaAudioManager.kt (312): SoundEffect, LammaAudioManager
- VoiceRecorderManager.kt (78): VoiceRecorderManager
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
- PalestinianCommentaryEngine.kt (330): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, ArabicNameNormalizer, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (294): TarneebEngine
- TrixEngine.kt (282): TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (208): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (227): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +2
- FastEntrySheets.kt (1276): FastRoundEntrySheet
- InteractiveComponents.kt (352): Modifier.bouncyClickable, DockNavItem, FloatingLuxuryNavBar, UniformSegmentedControl, AnimatedScoreText, ThemeSwatchCard, UpdateAvailableDialog
- PlayingCardVisuals.kt (285): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip, PlayingCardHeroHeader
### app/src/main/java/com/lamma/app/ui/screens/
- HomeScreen.kt (293): HomeScreen
- ScoreboardScreen.kt (803): ScoreboardScreen
- SessionSetupScreen.kt (300): SessionSetupScreen
- SessionsScreen.kt (138): SessionsScreen
- SettingsScreen.kt (726): SettingsScreen
- StatsScreen.kt (503): StatsScreen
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
- ic_chevron.xml (11)
- ic_club.xml (11)
- ic_crown.xml (11)
- ic_delete.xml (11)
- ic_diamond.xml (11)
- ic_double.xml (11)
- ic_edit.xml (11)
- ic_finish.xml (11)
- ic_globe.xml (11)
- ic_heart.xml (11)
- ic_history.xml (11)
- ic_launcher_background.xml (18)
- ic_launcher_foreground.xml (33)
- ic_mic.xml (11)
- ic_palette.xml (11)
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
- strings.xml (237)
- themes.xml (9)
### app/src/main/res/values-ar/
- strings.xml (237)
### app/src/main/res/xml/
- file_paths.xml (5)
- locales_config.xml (6)
### app/src/test/java/com/lamma/app/domain/
- PalestinianCommentaryTest.kt (50): PalestinianCommentaryTest
- PalestinianFeaturesTest.kt (58): PalestinianFeaturesTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- repo-map.md (17)
### scripts/
- generate_palestinian_voices.py (473): master_audio, synth_openai, synth_elevenlabs, synth_edge, ensure_piper_model, synth_piper_clean, main
### tools/
- repomap.py (151): files, symbols, build, main
- ui_audit.py (110): kt_files, audit, top, render, main
<!-- repomap:auto:end -->
