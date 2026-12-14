# Historico de Versoes - ClipFlutuante

## v1.0.0 - 2026-12-14
- Versao 1.0.0 definitiva do aplicativo Android ClipFlutuante em Kotlin e Jetpack Compose.
- Icone adaptativo do app com prancheta envolvida por aneis inclinados estilo Saturno (`ic_launcher` e `ic_launcher_round`).
- Barra superior padronizada com menu (`Cores`, `Sobre`), controle deslizante direto de opacidade, minimizar (`-`) e fechar (`X`) em vermelho.
- Monitoramento ativo e automatico da area de transferencia para captura de textos copiados, alem de captura manual e inclusao de novos itens.
- Gerenciador completo com copia com um toque, pin de fixacao no topo, edicao, exclusao individual e limpeza de itens nao fixados.
- Otimizacao de tamanho do APK: remocao de `material-icons-extended` com icones vetoriais XML leves, `isMinifyEnabled = true`, `isShrinkResources = true` no `release` e filtro ABI (`arm64-v8a`, `armeabi-v7a`).
- Persistencia local e verificacao/instalacao interna de atualizacoes na tela Sobre com historico sincronizado.
