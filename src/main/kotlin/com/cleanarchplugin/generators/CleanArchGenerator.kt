package com.cleanarchplugin.generators

import com.cleanarchplugin.dialog.GenerationMode
import com.cleanarchplugin.templates.Templates
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.PsiManager
import org.jetbrains.kotlin.idea.KotlinFileType

class CleanArchGenerator(
    private val project: Project,
    private val baseDirectory: VirtualFile,
    private val featureName: String,
    private val mode: GenerationMode
) {

    // Descobre o package a partir do caminho do diretório selecionado
    private val basePackage: String by lazy {
        val path = baseDirectory.path
        val srcIndex = path.indexOf("/kotlin/")
        if (srcIndex == -1) "com.example.${featureName.lowercase()}"
        else path.substring(srcIndex + 8).replace("/", ".")
    }

    fun generate() {
        WriteCommandAction.runWriteCommandAction(project, "Generate Clean Arch Feature", null, {
            when (mode) {
                GenerationMode.PRESENTATION_ONLY -> generatePresentation()
                GenerationMode.FULL_CLEAN_ARCH -> generateFullArch()
            }
        })
    }

    private fun generatePresentation() {
        val presentationDir = getOrCreateDirectory("presentation")

        createKtFile(
            directory = presentationDir,
            fileName = "${featureName}ViewModel.kt",
            content = Templates.viewModel(basePackage, featureName, fullArch = false)
        )
        createKtFile(
            directory = presentationDir,
            fileName = "${featureName}UiState.kt",
            content = Templates.uiState(basePackage, featureName)
        )
        createKtFile(
            directory = presentationDir,
            fileName = "${featureName}Screen.kt",
            content = Templates.screen(basePackage, featureName)
        )
    }

    private fun generateFullArch() {
        // Presentation
        val presentationDir = getOrCreateDirectory("presentation")
        createKtFile(presentationDir, "${featureName}ViewModel.kt", Templates.viewModel(basePackage, featureName, fullArch = true))
        createKtFile(presentationDir, "${featureName}UiState.kt", Templates.uiState(basePackage, featureName))
        createKtFile(presentationDir, "${featureName}Screen.kt", Templates.screen(basePackage, featureName))

        // Domain
        val domainUseCaseDir = getOrCreateDirectory("domain/usecase")
        val domainRepositoryDir = getOrCreateDirectory("domain/repository")
        createKtFile(domainUseCaseDir, "${featureName}UseCase.kt", Templates.useCase(basePackage, featureName))
        createKtFile(domainRepositoryDir, "${featureName}Repository.kt", Templates.repository(basePackage, featureName))

        // Data
        val dataRepositoryDir = getOrCreateDirectory("data/repository")
        createKtFile(dataRepositoryDir, "${featureName}RepositoryImpl.kt", Templates.repositoryImpl(basePackage, featureName))

        // DI
        val diDir = getOrCreateDirectory("di")
        createKtFile(diDir, "${featureName}Module.kt", Templates.koinModule(basePackage, featureName))
    }

    private fun getOrCreateDirectory(relativePath: String): PsiDirectory {
        val psiManager = PsiManager.getInstance(project)
        var current = baseDirectory

        relativePath.split("/").forEach { segment ->
            current = current.findChild(segment)
                ?: current.createChildDirectory(this, segment)
        }

        return psiManager.findDirectory(current)!!
    }

    private fun createKtFile(directory: PsiDirectory, fileName: String, content: String) {
        // Evita sobrescrever arquivo existente
        if (directory.findFile(fileName) != null) return

        val psiFile = PsiFileFactory.getInstance(project)
            .createFileFromText(fileName, KotlinFileType.INSTANCE, content)

        directory.add(psiFile)
    }
}
