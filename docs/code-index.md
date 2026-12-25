# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 125 ملفاً · 15946 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: lines.json 1534 · FastEntrySheets.kt 1101 · ScoreboardScreen.kt 877 · SettingsScreen.kt 538 · StatsScreen.kt 507 · PalestinianCommentaryEngine.kt 450 · sound_kit.py 417 · SessionSetupScreen.kt 412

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
- voice-pack.yml (74)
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
- LammaAudioManager.kt (245): SoundEffect, LammaAudioManager
- VoicePackInstaller.kt (64): VoicePackInstaller
- VoicePackManager.kt (189): VoicePackState, VoicePackManager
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
- UserPreferencesRepository.kt (100): ThemePreset, UserSettings, UserPreferencesRepository
### app/src/main/java/com/lamma/app/data/repository/
- LammaRepository.kt (384): PlayerStatsSummary, HeadToHeadSummary, PartnershipStatsSummary, GameStatsSummary, FullStatisticsReport, SessionEntity.rules, LammaRepository +1
### app/src/main/java/com/lamma/app/domain/commentary/
- MatchDirector.kt (97): RoundScene, MatchMoment, MatchDirector
- PalestinianCommentaryEngine.kt (450): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, ArabicNameNormalizer, CommentaryPhrase.addressedTo, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (320): TarneebEngine
- TrixEngine.kt (308): KingdomStatus, TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
- Teams.kt (13): teamNames, teamLabel, GameRulesConfig.bidsAsTeam
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (235): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (285): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +3
- FastEntrySheets.kt (1101): FastRoundEntrySheet
- Felt.kt (67): Modifier.felt, Emblem
- InteractiveComponents.kt (345): Modifier.bouncyClickable, DockNavItem, FloatingLuxuryNavBar, UniformSegmentedControl, AnimatedScoreText, ThemeSwatchCard, UpdateAvailableDialog
- KingdomStrip.kt (88): KingdomStrip
- MomentStamp.kt (147): StampMoment, MomentStamp
- PlayingCardVisuals.kt (137): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip
- ScoreFormat.kt (14): ltr, latinDigits, number, signed
- SeatTable.kt (140): SeatTable
- TeamBidEntry.kt (289): TeamBidEntry
- TeamBoard.kt (157): teamTitle, TeamBoard
- TeamSetup.kt (117): TeamSetup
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
- ScoreboardScreen.kt (877): ScoreboardScreen
- SessionSetupScreen.kt (412): SessionSetupScreen
- SessionsScreen.kt (209): SessionsScreen
- SettingsScreen.kt (538): SettingsScreen
- StatsScreen.kt (507): StatsScreen
- VoiceStudioSheet.kt (248): VoiceStudioSheet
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
- ic_launcher_background.xml (26)
- ic_launcher_foreground.xml (30)
- ic_launcher_monochrome.xml (13)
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
- ic_launcher.xml (7)
- ic_launcher_round.xml (7)
### app/src/main/res/values/
- colors.xml (5)
- strings.xml (265)
- themes.xml (8)
### app/src/main/res/values-ar/
- strings.xml (265)
### app/src/main/res/xml/
- file_paths.xml (5)
- locales_config.xml (6)
### app/src/test/java/com/lamma/app/audio/
- VoicePackInstallerTest.kt (77): VoicePackInstallerTest
### app/src/test/java/com/lamma/app/data/
- StatisticsTest.kt (78): StatisticsTest
### app/src/test/java/com/lamma/app/domain/
- MatchDirectorTest.kt (91): MatchDirectorTest
- PalestinianCommentaryTest.kt (78): PalestinianCommentaryTest
- PalestinianFeaturesTest.kt (59): PalestinianFeaturesTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TeamTarneebTest.kt (71): TeamTarneebTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- repo-map.md (62)
### scripts/
- sound_kit.py (417): t, band, doum, tek, ka, riq, clap +29
- voice_pack.py (185): items, norm, best_prefix, cut_tail, master, generate, assemble
### tools/
- repomap.py (151): files, symbols, build, main
- ui_audit.py (224): waived, code_files, chunks, call_rx, movers, indeterminate, missing_desc +5
### voice/
- LICENSES.md (6)
- lines.json (1534)
<!-- repomap:auto:end -->
