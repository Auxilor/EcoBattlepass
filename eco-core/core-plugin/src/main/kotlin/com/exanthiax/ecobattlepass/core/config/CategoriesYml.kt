package com.exanthiax.ecobattlepass.core.config

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.core.plugin.EcoPlugin

/** The single-file categories.yml layout, still read so old installs keep loading. */
class CategoriesYml(plugin: EcoPlugin) : BaseConfig("categories", plugin, false, ConfigType.YAML)
