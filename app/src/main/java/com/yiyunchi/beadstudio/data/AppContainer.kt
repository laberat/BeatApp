package com.yiyunchi.beadstudio.data

import android.app.Application
import android.content.Context
import com.yiyunchi.beadstudio.agent.guide.BuildConfigGuideGatewayConfigProvider
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayConfigResolver
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayMode
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayStatusFormatter
import com.yiyunchi.beadstudio.agent.guide.GuideGeneratorMode
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideGenerator
import com.yiyunchi.beadstudio.agent.guide.PromptBasedProjectGuideAgent
import com.yiyunchi.beadstudio.agent.guide.ResilientProjectGuideGenerator
import com.yiyunchi.beadstudio.agent.guide.SimulatedPromptGuideTextModelGateway
import com.yiyunchi.beadstudio.agent.guide.RuleBasedProjectGuideAgent
import com.yiyunchi.beadstudio.agent.guide.UnavailablePromptGuideTextModelGateway
import com.yiyunchi.beadstudio.BeadStudioApplication
import com.yiyunchi.beadstudio.data.local.BeadStudioDatabase

class AppContainer(
    context: Context
) {
    private val guideGatewayConfig = BuildConfigGuideGatewayConfigProvider.load()
    private val resolvedGuideConfig = GuideGatewayConfigResolver.resolve(guideGatewayConfig)

    val projectGuideMode = resolvedGuideConfig.generatorMode
    val projectGuideGatewayMode = resolvedGuideConfig.gatewayMode

    private val ruleBasedGuideGenerator = RuleBasedProjectGuideAgent()

    val projectGuideGenerator: ProjectGuideGenerator = when (projectGuideMode) {
        GuideGeneratorMode.RULE_BASED -> ruleBasedGuideGenerator
        GuideGeneratorMode.PROMPT_SIMULATED -> ResilientProjectGuideGenerator(
            primary = PromptBasedProjectGuideAgent(
                gateway = SimulatedPromptGuideTextModelGateway()
            ),
            fallback = ruleBasedGuideGenerator
        )
        GuideGeneratorMode.PROMPT_PLACEHOLDER -> ResilientProjectGuideGenerator(
            primary = PromptBasedProjectGuideAgent(
                gateway = UnavailablePromptGuideTextModelGateway()
            ),
            fallback = ruleBasedGuideGenerator
        )
    }
    val projectGuideGeneratorLabel: String
        get() = when (projectGuideMode) {
            GuideGeneratorMode.RULE_BASED -> "本地规则版，Harness 已接通"
            GuideGeneratorMode.PROMPT_SIMULATED -> "提示词模拟版，失败回退到本地规则"
            GuideGeneratorMode.PROMPT_PLACEHOLDER -> "真实模型占位版，当前失败回退到本地规则"
        }
    val projectGuideGatewayLabel: String
        get() = when (projectGuideGatewayMode) {
            GuideGatewayMode.NONE -> "网关：未使用，直接走本地规则"
            GuideGatewayMode.SIMULATED ->
                "网关：模拟文本网关，模型 ${resolvedGuideConfig.modelName}"
            GuideGatewayMode.PLACEHOLDER -> buildString {
                append("网关：真实模型占位，模型 ${resolvedGuideConfig.modelName}")
                append(if (resolvedGuideConfig.isApiKeyConfigured) "，已检测到密钥占位" else "，尚未配置密钥")
            }
        }
    val projectGuideFallbackLabel: String
        get() = "回退：主链路失败时自动切回本地规则版，目标 API ${resolvedGuideConfig.apiBase}"
    val projectGuideConfigLabel: String
        get() = GuideGatewayStatusFormatter.configStatusLabel(resolvedGuideConfig)
    val projectsMigrationMonitor = ProjectsMigrationMonitor()

    private val fileProjectsRepositoryImpl: FileProjectsRepository by lazy {
        FileProjectsRepository(context)
    }

    private val roomProjectsRepositoryImpl: RoomProjectsRepository by lazy {
        RoomProjectsRepository(database)
    }

    val database: BeadStudioDatabase by lazy {
        BeadStudioDatabase.create(context)
    }

    val fileProjectsRepository: ProjectsRepository by lazy {
        fileProjectsRepositoryImpl
    }

    val roomProjectsRepository: ProjectsRepository by lazy {
        roomProjectsRepositoryImpl
    }

    val projectsRepository: ProjectsRepository by lazy {
        MigratingProjectsRepository(
            fileRepository = fileProjectsRepositoryImpl,
            roomRepository = roomProjectsRepositoryImpl,
            migrationMonitor = projectsMigrationMonitor
        )
    }
}

val Application.appContainer: AppContainer
    get() = (this as BeadStudioApplication).appContainer
