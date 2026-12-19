package wiki.ecohub.ecobattlepass

import wiki.ecohub.ecobattlepass.api.EcoBattlePassApi
import wiki.ecohub.ecobattlepass.commands.CommandMessages
import wiki.ecohub.ecobattlepass.commands.CommandServices
import wiki.ecohub.ecobattlepass.commands.PassCommands
import wiki.ecohub.ecobattlepass.commands.ecoBattlePassCommand
import wiki.ecohub.ecobattlepass.core.api.EcoBattlePassServices
import wiki.ecohub.ecobattlepass.core.config.CategoriesYml
import wiki.ecohub.ecobattlepass.core.error.LoadReport
import wiki.ecohub.ecobattlepass.core.event.BukkitEventDispatcher
import wiki.ecohub.ecobattlepass.core.persistence.BattlePassDataKeys
import wiki.ecohub.ecobattlepass.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecobattlepass.core.registry.CategoryOptions
import wiki.ecohub.ecobattlepass.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecobattlepass.core.time.DurationFormatter
import wiki.ecohub.ecobattlepass.display.CategoryText
import wiki.ecohub.ecobattlepass.display.MenuNavigation
import wiki.ecohub.ecobattlepass.display.PassText
import wiki.ecohub.ecobattlepass.display.TaskText
import wiki.ecohub.ecobattlepass.libreforge.LibreforgeRegistrations
import wiki.ecohub.ecobattlepass.libreforge.PassNodeServices
import wiki.ecohub.ecobattlepass.libreforge.QuestNodeServices
import wiki.ecohub.ecobattlepass.passes.integration.BattlePassLevelling
import wiki.ecohub.ecobattlepass.passes.integration.BattlePassLoader
import wiki.ecohub.ecobattlepass.passes.integration.BattlePassPlaceholders
import wiki.ecohub.ecobattlepass.passes.integration.MaxTierListener
import wiki.ecohub.ecobattlepass.passes.integration.PremiumListener
import wiki.ecohub.ecobattlepass.passes.integration.TierMenuSettings
import wiki.ecohub.ecobattlepass.passes.model.EmptyDisplayMode
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.BattlePassService
import wiki.ecohub.ecobattlepass.passes.service.PassProgressService
import wiki.ecohub.ecobattlepass.passes.service.PassResetService
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimRequestService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimService
import wiki.ecohub.ecobattlepass.passes.service.claim.TierClaimService
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import wiki.ecohub.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.ecobattlepass.passes.ui.BattlePassMenu
import wiki.ecohub.ecobattlepass.passes.ui.BattleTiersMenu
import wiki.ecohub.ecobattlepass.passes.ui.TierItemCache
import wiki.ecohub.ecobattlepass.passes.ui.TierLore
import wiki.ecohub.ecobattlepass.passes.ui.TierMenuContext
import wiki.ecohub.ecobattlepass.passes.ui.TierUpMessages
import wiki.ecohub.ecobattlepass.quests.integration.CategoryLoader
import wiki.ecohub.ecobattlepass.quests.integration.CategoryPlaceholders
import wiki.ecohub.ecobattlepass.quests.integration.QuestCompleteListener
import wiki.ecohub.ecobattlepass.quests.integration.QuestLoader
import wiki.ecohub.ecobattlepass.quests.integration.SeasonPlaceholders
import wiki.ecohub.ecobattlepass.quests.integration.TaskLoader
import wiki.ecohub.ecobattlepass.quests.service.QuestProgressService
import wiki.ecohub.ecobattlepass.quests.service.category.Category
import wiki.ecohub.ecobattlepass.quests.service.category.CategoryResetService
import wiki.ecohub.ecobattlepass.quests.service.category.CategoryService
import wiki.ecohub.ecobattlepass.quests.service.quest.BattleQuest
import wiki.ecohub.ecobattlepass.quests.service.quest.QuestCompletionService
import wiki.ecohub.ecobattlepass.quests.service.quest.QuestSelectionService
import wiki.ecohub.ecobattlepass.quests.service.task.BattleTask
import wiki.ecohub.ecobattlepass.quests.service.task.BattleTaskService
import wiki.ecohub.ecobattlepass.quests.service.task.TaskBindingService
import wiki.ecohub.ecobattlepass.quests.service.task.TaskProgressService
import wiki.ecohub.ecobattlepass.quests.service.task.TaskStore
import wiki.ecohub.ecobattlepass.quests.ui.CategoriesMenu
import wiki.ecohub.ecobattlepass.quests.ui.QuestIcon
import wiki.ecohub.ecobattlepass.quests.ui.QuestMessages
import wiki.ecohub.ecobattlepass.quests.ui.QuestsMenu
import wiki.ecohub.ecobattlepass.rewards.integration.RewardLoader
import wiki.ecohub.ecobattlepass.rewards.service.Reward
import wiki.ecohub.ecobattlepass.rewards.service.RewardService
import wiki.ecohub.ecobattlepass.rewards.ui.RewardMessages
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.progression.xp.XpMultipliers
import wiki.ecohub.provider.metrics.EcoMetricsChart

/** Composition root: wiring only. */
class EcoBattlePassPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = BattlePassDataKeys(this)
    private val store = PassProgressStore()
    private val selection = QuestSelectionService()

    private val rewardRegistry = ConfigDrivenRegistry<Reward>(
        id = "reward",
        directory = "rewards",
        displayName = "rewards",
        loader = RewardLoader(),
        report = report
    )
    private val rewardService = RewardService(rewardRegistry, BukkitEventDispatcher)
    private val taskRegistry = ConfigDrivenRegistry<BattleTask>(
        id = "task",
        directory = "tasks",
        displayName = "tasks",
        loader = TaskLoader(),
        report = report
    )
    private val questRegistry = ConfigDrivenRegistry<BattleQuest>(
        id = "quests",
        directory = "quests",
        displayName = "quests",
        loader = QuestLoader(taskRegistry::find),
        report = report
    )
    private val passRegistry = ConfigDrivenRegistry<BattlePass>(
        id = "battlepasses",
        directory = "battlepasses",
        displayName = "battlepasses",
        loader = BattlePassLoader(this, keys, rewardService::getReward),
        report = report
    )
    private val categoryRegistry = ConfigDrivenRegistry<Category>(
        id = "categories",
        directory = "categories",
        displayName = "categories",
        loader = CategoryLoader(this, keys, passRegistry::find, questRegistry::find, selection),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "categories.yml", section = "categories"),
            onBeforeReload = ::unbindTasks
        )
    )

    private val passService = BattlePassService(passRegistry)
    private val categoryService = CategoryService(categoryRegistry)
    private val taskService = BattleTaskService(taskRegistry)
    private val taskStore = TaskStore { categoryService.activeTasks() }
    private val questCompletion = QuestCompletionService(taskStore, BukkitEventDispatcher)
    private val premium = PremiumService(this, store, BukkitEventDispatcher)
    private val tierSettings = TierMenuSettings(this)
    private val claims = ClaimService(store, premium, rewardService, BukkitEventDispatcher) {
        tierSettings.emptyDisplayMode == EmptyDisplayMode.NORMAL
    }
    private val claimRequests = ClaimRequestService(store, premium, claims)
    private val progression = ProgressionService(store, BukkitEventDispatcher, ::multiplierOf, logger)
    private val taskProgress = TaskProgressService(
        taskStore,
        questCompletion,
        premium,
        BukkitEventDispatcher,
        ::isDisabledIn
    )
    private val bindings: TaskBindingService = TaskBindingService(categoryService, taskProgress, logger)
    private val categoryReset = CategoryResetService(
        this,
        categoryService,
        selection,
        bindings,
        questCompletion,
        BukkitEventDispatcher
    )
    private val passReset = PassResetService(store, categoryService, questCompletion)
    private val levelling = BattlePassLevelling(passService, store, progression)

    private val durations = DurationFormatter(this)
    private val passText = PassText(this, store, claims, progression)
    private val categoryText = CategoryText(this, questCompletion, durations)
    private val taskText = TaskText(this, taskProgress)
    private val tierLore = TierLore(this, premium, passText)
    private val tierCache = TierItemCache(this)
    private val questIcons = QuestIcon(this, categoryText, taskText)

    private val navigation: MenuNavigation = Navigation()

    private val passMenu: BattlePassMenu = BattlePassMenu(this, store, passText, tierLore, navigation)
    private val tiersMenu: BattleTiersMenu = BattleTiersMenu(
        TierMenuContext(this, store, claims, premium, passText, tierLore),
        tierSettings,
        tierCache,
        navigation
    )
    private val categoriesMenu: CategoriesMenu = CategoriesMenu(
        this,
        categoryService,
        passText,
        categoryText,
        navigation
    )
    private val questsMenu: QuestsMenu = QuestsMenu(this, categoryText, questIcons, navigation)

    private val commandServices: CommandServices = CommandServices(
        passService,
        categoryService,
        progression,
        premium,
        taskProgress,
        passReset
    )
    private val commandMessages: CommandMessages = CommandMessages(this, passText, categoryText, taskText)
    private val passCommands: PassCommands = PassCommands(
        this,
        commandServices,
        claimRequests,
        tierCache,
        commandMessages,
        navigation
    )

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val placeholderSources = listOf(
        BattlePassPlaceholders(passService, store, claims, passText, tierLore),
        SeasonPlaceholders(passService, categoryService, questCompletion, durations),
        CategoryPlaceholders(categoryService, questCompletion, durations)
    )

    init {
        getConfigHandler().addConfig(CategoriesYml(this))
    }

    override fun handleEnable() {
        bindings.update()

        LibreforgeRegistrations(
            this,
            PassNodeServices(passService, premium, progression, levelling),
            QuestNodeServices(categoryService, taskService, taskProgress)
        ).register()

        tierSettings.reload()

        server.servicesManager.register(
            EcoBattlePassApi::class.java,
            EcoBattlePassServices(
                passes = passService,
                progress = PassProgressService(passService, store, progression, premium, passReset),
                claims = TierClaimService(passService, claims, claimRequests),
                categories = categoryService,
                quests = QuestProgressService(categoryService, questCompletion, taskProgress),
                rewards = rewardService
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        bindings.update()
        tierSettings.reload()
        placeholderRegistrar.registerAll(placeholderSources)
        passService.getPasses().forEach { passCommands.register(it) }

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun createTasks() {
        scheduler.async().runTimer(delay = 1L, repeat = 100L) {
            categoryReset.resetDue()
            bindings.tick()
        }
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        rewardRegistry,
        taskRegistry,
        questRegistry,
        passRegistry,
        categoryRegistry
    )

    override fun loadListeners(): List<Listener> = listOf(
        PremiumListener(passService, premium),
        TierUpMessages(this, passText),
        MaxTierListener(store),
        QuestCompleteListener(QuestMessages(this, questIcons, categoryText, passText), progression),
        RewardMessages(this)
    )

    override fun loadPluginCommands(): List<EcoCommand> =
        listOf(ecoBattlePassCommand(commandServices, commandMessages, navigation))

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_battlepasses") { passRegistry.all().size },
        EcoMetricsChart.SingleLine("total_quests") { questRegistry.all().size },
        EcoMetricsChart.SingleLine("total_tasks") { taskRegistry.all().size },
        EcoMetricsChart.SingleLine("total_rewards") { rewardService.getRewards().size },
        EcoMetricsChart.SingleLine("total_categories") { categoryRegistry.all().size },
        EcoMetricsChart.AdvancedPie("uses_premium") {
            val online = Bukkit.getOnlinePlayers()
            val premiumCount = online.count { player -> passRegistry.all().any { premium.hasPremium(player, it) } }
            mapOf("Premium" to premiumCount, "Free" to online.size - premiumCount)
        }
    )

    private fun multiplierOf(player: Player): Double = XpMultipliers.multiplierOf(player, this)

    private fun unbindTasks() {
        bindings.unbindAll()
    }

    private inner class Navigation : MenuNavigation {
        override fun openPass(player: Player, pass: BattlePass) {
            passMenu.open(player, pass)
        }

        override fun openTiers(player: Player, pass: BattlePass, backButton: Boolean) {
            tiersMenu.open(player, pass, backButton)
        }

        override fun openCategories(player: Player, pass: BattlePass, backButton: Boolean) {
            categoriesMenu.open(player, pass, backButton)
        }

        override fun openQuests(player: Player, category: Category, backButton: Boolean) {
            questsMenu.open(player, category, backButton)
        }
    }
}
