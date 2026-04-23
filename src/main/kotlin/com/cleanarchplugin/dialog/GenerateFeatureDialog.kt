package com.cleanarchplugin.dialog

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.ui.components.JBRadioButton
import com.intellij.ui.components.JBTextField
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.*

enum class GenerationMode {
    PRESENTATION_ONLY,  // ViewModel + UiState + Screen
    FULL_CLEAN_ARCH     // + UseCase + Repository + Koin Module
}

class GenerateFeatureDialog(project: Project) : DialogWrapper(project) {

    private val featureNameField = JBTextField(20)
    private val radioPresentation = JBRadioButton("Presentation only (ViewModel + UiState + Screen)")
    private val radioFullArch = JBRadioButton("Full Clean Arch (+ UseCase + Repository + Koin Module)", true)

    init {
        title = "Android Clean Arch Generator"
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(4, 8, 4, 8)
        }

        // Feature name label
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0
        panel.add(JLabel("Feature name:"), gbc)

        // Feature name input
        gbc.gridx = 1; gbc.weightx = 1.0
        featureNameField.toolTipText = "Ex: Login, Home, UserProfile"
        panel.add(featureNameField, gbc)

        // Separator
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2
        panel.add(JSeparator(), gbc)

        // Generation mode label
        gbc.gridy = 2; gbc.gridwidth = 2
        panel.add(JLabel("Generation mode:"), gbc)

        // Radio buttons
        val group = ButtonGroup()
        group.add(radioPresentation)
        group.add(radioFullArch)

        gbc.gridy = 3
        panel.add(radioPresentation, gbc)

        gbc.gridy = 4
        panel.add(radioFullArch, gbc)

        return panel
    }

    override fun getPreferredFocusedComponent() = featureNameField

    override fun doValidate(): ValidationInfo? {
        val name = featureNameField.text.trim()
        if (name.isEmpty()) return ValidationInfo("Feature name cannot be empty", featureNameField)
        if (!name[0].isUpperCase()) return ValidationInfo("Feature name must start with uppercase (ex: Login)", featureNameField)
        if (!name.all { it.isLetterOrDigit() }) return ValidationInfo("Use only letters and numbers", featureNameField)
        return null
    }

    fun getFeatureName(): String = featureNameField.text.trim()

    fun getGenerationMode(): GenerationMode = when {
        radioFullArch.isSelected -> GenerationMode.FULL_CLEAN_ARCH
        else -> GenerationMode.PRESENTATION_ONLY
    }
}
