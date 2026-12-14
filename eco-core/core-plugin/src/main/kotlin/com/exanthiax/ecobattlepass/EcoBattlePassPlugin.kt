package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.api.EcoBattlePassApi
import com.exanthiax.ecobattlepass.commands.CommandMessages
import com.exanthiax.ecobattlepass.commands.CommandServices
import com.exanthiax.ecobattlepass.commands.PassCommands
import com.exanthiax.ecobattlepass.commands.ecoBattlePassCommand
import com.exanthiax.ecobattlepass.core.api.EcoBattlePassServices
import com.exanthiax.ecobattlepass.core.config.CategoriesYml
import com.exanthiax.ecobattlepass.core.error.LoadReport
import com.exanthiax.ecobattlepass.core.event.BukkitEventDispatcher
import com.exanthiax.ecobattlepass.core.persistence.BattlePassDataKeys
import com.exanthiax.ecobattlepass.core.placeholders.PlaceholderRegistrar
import com.exanthiax.ecobattlepass.core.registry.CategoryOptions
import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry
import com.exanthiax.ecobattlepass.core.time.DurationFormatter
import com.exanthiax.ecobattlepass.display.CategoryText
import com.exanthiax.ecobattlepass.display.MenuNavigation
import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.display.TaskText
import com.exanthiax.ecobattlepass.libreforge.LibreforgeRegistrations
import com.exanthiax.ecobattlepass.libreforge.PassNodeServices
import com.exanthiax.ecobattlepass.libreforge.QuestNodeServices
import com.exanthiax.ecobattlepass.passes.integration.BattlePassLevelling
import com.exanthiax.ecobattlepass.passes.integration.BattlePassLoader
import com.exanthiax.ecobattlepass.passes.integration.BattlePassPlaceholders
import com.exanthiax.ecobattlepass.passes.integration.MaxTierListener
import com.exanthiax.ecobattlepass.passes.integration.PremiumListener
import com.exanthiax.ecobattlepass.passes.integration.TierMenuSettings
import com.exanthiax.ecobattlepass.passes.model.EmptyDisplayMode
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.PassProgressService
import com.exanthiax.ecobattlepass.passes.service.PassResetService
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimRequestService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimService
import com.exanthiax.ecobattlepass.passes.service.claim.TierClaimService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import com.exanthiax.ecobattlepass.passes.ui.BattlePassMenu
import com.exanthiax.ecobattlepass.passes.ui.BattleTiersMenu
import com.exanthiax.ecobattlepass.passes.ui.TierItemCache
import com.exanthiax.ecobattlepass.passes.ui.TierLore
import com.exanthiax.ecobattlepass.passes.ui.TierMenuContext
import com.exanthiax.ecobattlepass.passes.ui.TierUpMessages
import com.exanthiax.ecobattlepass.quests.integration.CategoryLoader
import com.exanthiax.ecobattlepass.quests.integration.CategoryPlaceholders
import com.exanthiax.ecobattlepass.quests.integration.QuestCompleteListener
import com.exanthiax.ecobattlepass.quests.integration.QuestLoader
import com.exanthiax.ecobattlepass.quests.integration.SeasonPlaceholders
import com.exanthiax.ecobattlepass.quests.integration.TaskLoader
import com.exanthiax.ecobattlepass.quests.service.QuestProgressService
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.category.CategoryResetService
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.BattleQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import com.exanthiax.ecobattlepass.quests.service.quest.QuestSelectionService
import com.exanthiax.ecobattlepass.quests.service.task.BattleTask
import com.exanthiax.ecobattlepass.quests.service.task.BattleTaskService
import com.exanthiax.ecobattlepass.quests.service.task.TaskBindingService
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import com.exanthiax.ecobattlepass.quests.service.task.TaskStore
import com.exanthiax.ecobattlepass.quests.ui.CategoriesMenu
import com.exanthiax.ecobattlepass.quests.ui.QuestIcon
import com.exanthiax.ecobattlepass.quests.ui.QuestMessages
import com.exanthiax.ecobattlepass.quests.ui.QuestsMenu
import com.exanthiax.ecobattlepass.rewards.integration.RewardLoader
import com.exanthiax.ecobattlepass.rewards.service.Reward
import com.exanthiax.ecobattlepass.rewards.service.RewardService
import com.exanthiax.ecobattlepass.rewards.ui.RewardMessages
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
