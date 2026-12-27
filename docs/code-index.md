# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 138 ملفاً · 19657 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: lines.json 3725 · FastEntrySheets.kt 1101 · ScoreboardScreen.kt 936 · SettingsScreen.kt 590 · StatsScreen.kt 506 · SessionSetupScreen.kt 452 · PalestinianCommentaryEngine.kt 420 · sound_kit.py 417

### ./
- CLAUDE.md (76)
- README.md (66)
- build.gradle.kts (8)
- settings.gradle.kts (17)
- version.json (5)
### .github/workflows/
- apply-to-all-repos.yml (106)
- build.yml (142)
- new-project.yml (95)
- repomap.yml (41)
- screens.yml (110)
- unpack-zip.yml (79)
- voice-pack.yml (74)
### app/
- build.gradle.kts (151)
### app/schemas/com.lamma.app.data.local.LammaDatabase/
- 1.json (376)
### app/src/main/
- AndroidManifest.xml (52)
### app/src/main/java/com/lamma/app/
- AppContainer.kt (29): AppContainer
- LammaApplication.kt (14): LammaApplication
- MainActivity.kt (80): MainActivity
### app/src/main/java/com/lamma/app/audio/
- LammaAudioManager.kt (284): SoundEffect, NameVoice, LammaAudioManager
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
- UserPreferencesRepository.kt (117): ThemePreset, UserSettings, UserPreferencesRepository
### app/src/main/java/com/lamma/app/data/repository/
- LammaRepository.kt (384): PlayerStatsSummary, HeadToHeadSummary, PartnershipStatsSummary, GameStatsSummary, FullStatisticsReport, SessionEntity.rules, LammaRepository +1
### app/src/main/java/com/lamma/app/domain/commentary/
- MatchDirector.kt (109): RoundScene, MatchMoment, MatchDirector
- NameBank.kt (77)
- PalestinianCommentaryEngine.kt (420): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, ArabicNameNormalizer, CommentaryPhrase.addressedTo, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (320): TarneebEngine
- TrixEngine.kt (308): KingdomStatus, TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
- Teams.kt (13): teamNames, teamLabel, GameRulesConfig.bidsAsTeam
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (242): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (285): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +3
- FastEntrySheets.kt (1101): FastRoundEntrySheet
- Felt.kt (67): Modifier.felt, Emblem
- InteractiveComponents.kt (343): Modifier.bouncyClickable, DockNavItem, FloatingLuxuryNavBar, UniformSegmentedControl, AnimatedScoreText, ThemeSwatchCard, UpdateAvailableDialog
- KingdomStrip.kt (88): KingdomStrip
- MomentStamp.kt (147): StampMoment, MomentStamp
- NameVoiceSheet.kt (174): NameVoiceSheet
- PlayingCardVisuals.kt (137): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip
- PrivacySheet.kt (54): PrivacySheet
- RoundClock.kt (171): RoundClock, RoundClockChip, RoundClockSheet, RoundLimitStepper
- ScoreFormat.kt (14): ltr, latinDigits, number, signed
- SeatTable.kt (140): SeatTable
- SystemBarsFrame.kt (73): SystemBarsFrame, sheetWindowInsets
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
- HomeScreen.kt (342): GameType.cardSuit, HomeScreen
- ScoreboardScreen.kt (936): ScoreboardScreen
- SessionSetupScreen.kt (452): SessionSetupScreen
- SessionsScreen.kt (208): SessionsScreen
- SettingsScreen.kt (590): SettingsScreen
- StatsScreen.kt (506): StatsScreen
- VoiceStudioSheet.kt (255): VoiceStudioSheet
### app/src/main/java/com/lamma/app/ui/theme/
- Theme.kt (284): LammaExtendedColors, lammaPalette, LammaTheme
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
- ic_launcher_background.xml (41)
- ic_launcher_foreground.xml (49)
- ic_launcher_monochrome.xml (13)
- ic_mic.xml (24)
- ic_palette.xml (21)
- ic_play.xml (11)
- ic_players.xml (34)
- ic_redo.xml (14)
- ic_restore.xml (18)
- ic_screen.xml (24)
- ic_settings.xml (34)
- ic_shield.xml (24)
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
- strings.xml (296)
- themes.xml (8)
### app/src/main/res/values-ar/
- strings.xml (296)
### app/src/main/res/xml/
- file_paths.xml (5)
- locales_config.xml (6)
### app/src/play/
- AndroidManifest.xml (10)
### app/src/test/java/com/lamma/app/audio/
- VoicePackInstallerTest.kt (77): VoicePackInstallerTest
### app/src/test/java/com/lamma/app/data/
- StatisticsTest.kt (78): StatisticsTest
### app/src/test/java/com/lamma/app/domain/
- MatchDirectorTest.kt (103): MatchDirectorTest
- PalestinianCommentaryTest.kt (87): PalestinianCommentaryTest
- PalestinianFeaturesTest.kt (59): PalestinianFeaturesTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TeamTarneebTest.kt (71): TeamTarneebTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- play-store.md (64)
- privacy-policy.md (36)
- repo-map.md (70)
### scripts/
- name_bank.py (14)
- sound_kit.py (417): t, band, doum, tek, ka, riq, clap +29
- voice_pack.py (206): items, norm, best_prefix, cut_tail, master, announce, generate +1
### tools/
- repomap.py (151): files, symbols, build, main
- screens.py (208): run, shell, nodes, bounds, tabs, emulator, slug +2
- ui_audit.py (279): waived, code_files, chunks, call_rx, movers, indeterminate, missing_desc +5
### voice/
- LICENSES.md (6)
- lines.json (3725)
<!-- repomap:auto:end -->
