# code-index (يُولَّد تلقائياً — لا تقرأه كاملاً)

> الاستعمال: `Grep "اسم_الرمز" docs/code-index.md` ثم Read بنطاق أسطر من الملف الناتج.

<!-- repomap:auto:start (tools/repomap.py — لا تعدّل يدوياً) -->
## Code index (auto)
> 78 ملفاً · 7892 سطراً. للتفاصيل: Grep باسم الرمز ثم Read بنطاق أسطر، لا تقرأ الملفات الكبيرة كاملة.
> الأكبر: FastEntrySheets.kt 938 · ScoreboardScreen.kt 699 · SettingsScreen.kt 346 · LammaRepository.kt 330 · SessionSetupScreen.kt 300 · TarneebEngine.kt 294 · PlayingCardVisuals.kt 285 · TrixEngine.kt 270

### ./
- CLAUDE.md (44)
- README.md (44)
- build.gradle.kts (8)
- settings.gradle.kts (17)
- version.json (5)
### .github/workflows/
- apply-to-all-repos.yml (106)
- build.yml (124)
- new-project.yml (95)
- repomap.yml (41)
- unpack-zip.yml (79)
### app/
- build.gradle.kts (119)
### app/src/main/
- AndroidManifest.xml (25)
### app/src/main/java/com/lamma/app/
- AppContainer.kt (19): AppContainer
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
- UserPreferencesRepository.kt (83): ThemePreset, UserSettings, UserPreferencesRepository
### app/src/main/java/com/lamma/app/data/repository/
- LammaRepository.kt (330): PlayerStatsSummary, HeadToHeadSummary, PartnershipStatsSummary, GameStatsSummary, FullStatisticsReport, LammaRepository
### app/src/main/java/com/lamma/app/domain/commentary/
- PalestinianCommentaryEngine.kt (128): CommentaryCategory, CommentaryIntensity, CommentaryPhrase, PalestinianCommentaryEngine
### app/src/main/java/com/lamma/app/domain/engine/
- SmartScoreBalancer.kt (117): SlotState, BalanceSlot, SmartBalanceState, SmartScoreBalancer
- TarneebEngine.kt (294): TarneebEngine
- TrixEngine.kt (270): TrixEngine
### app/src/main/java/com/lamma/app/domain/model/
- GameModels.kt (188): GameType, TrixContract, Multiplier, GameRulesConfig, TrixRoundInput, TarneebRoundInput, ValidationErrorCode +3
### app/src/main/java/com/lamma/app/ui/
- LammaApp.kt (196): LammaApp
### app/src/main/java/com/lamma/app/ui/components/
- CommonComponents.kt (227): GameType.titleRes, GameType.descRes, GameType.iconRes, TrixContract.labelRes, ValidationIssue.localizedMessage, LammaIcon, NumberStepperRow +2
- FastEntrySheets.kt (938): FastRoundEntrySheet
- PlayingCardVisuals.kt (285): PlayingCardSuit, suitTintColor, LuxuryPlayingCard, CardCornerPip, PlayingCardHeroHeader
### app/src/main/java/com/lamma/app/ui/screens/
- HomeScreen.kt (234): HomeScreen
- ScoreboardScreen.kt (699): ScoreboardScreen
- SessionSetupScreen.kt (300): SessionSetupScreen
- SessionsScreen.kt (138): SessionsScreen
- SettingsScreen.kt (346): SettingsScreen
- StatsScreen.kt (241): StatsScreen
### app/src/main/java/com/lamma/app/ui/theme/
- Theme.kt (198): LammaExtendedColors, LammaTheme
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
- ic_stats.xml (11)
- ic_trophy.xml (11)
- ic_undo.xml (11)
- ic_warning.xml (11)
### app/src/main/res/mipmap-anydpi-v26/
- ic_launcher.xml (6)
- ic_launcher_round.xml (6)
### app/src/main/res/values/
- strings.xml (190)
- themes.xml (9)
### app/src/main/res/values-ar/
- strings.xml (190)
### app/src/main/res/xml/
- locales_config.xml (6)
### app/src/test/java/com/lamma/app/domain/
- PalestinianCommentaryTest.kt (37): PalestinianCommentaryTest
- SmartScoreBalancerTest.kt (82): SmartScoreBalancerTest
- TarneebEngineTest.kt (157): TarneebEngineTest
- TrixEngineTest.kt (133): TrixEngineTest
### docs/
- repo-map.md (17)
### scripts/
- generate_palestinian_voices.py (99): synth_one, main
### tools/
- repomap.py (146): files, symbols, build, main
<!-- repomap:auto:end -->
