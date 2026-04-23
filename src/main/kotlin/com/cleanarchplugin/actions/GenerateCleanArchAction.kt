package com.cleanarchplugin.actions

import com.cleanarchplugin.dialog.GenerateFeatureDialog
import com.cleanarchplugin.generators.CleanArchGenerator
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys

class GenerateCleanArchAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val selectedFile = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        // Garante que é um diretório
        val directory = if (selectedFile.isDirectory) selectedFile
        else selectedFile.parent ?: return

        // Abre o dialog de configuração
        val dialog = GenerateFeatureDialog(project)
        if (!dialog.showAndGet()) return // usuário cancelou

        val featureName = dialog.getFeatureName()
        val mode = dialog.getGenerationMode()

        // Gera os arquivos
        CleanArchGenerator(
            project = project,
            baseDirectory = directory,
            featureName = featureName,
            mode = mode
        ).generate()
    }

    override fun update(e: AnActionEvent) {
        // Habilita a action apenas quando um diretório está selecionado
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabled = file != null && file.isDirectory
        e.presentation.isVisible = true
    }
}
