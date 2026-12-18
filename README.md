# Triagem - Bloqueie chamadas desconhecidas, mas deixe passar quem insiste.

**Triagem** é um aplicativo Android que rejeita ligações de números que não estão nos seus contatos, mas libera o número que ligar de novo dentro de um tempo que você define. Tudo roda no próprio celular, sem internet, sem anúncios e sem enviar nada para lugar nenhum.

Feito para quem recebe ligação de spam toda hora, mas não quer perder uma chamada importante de alguém que ainda não está salvo na agenda.

<p align="center">
  <img width="270" alt="Screenshot_Triagem" src="https://github.com/user-attachments/assets/e67a18b9-c649-40c6-aaa2-9485d7feb20b" />
</p>

---

## Sobre o Projeto

Este projeto nasceu de um problema do dia a dia: receber ligações de números desconhecidos o tempo todo. Os aplicativos de bloqueio que existem são cheios de anúncios e nenhum deles tem a função que eu queria: bloquear o número desconhecido na primeira ligação, mas deixar a chamada tocar se o mesmo número insistir.

A proposta foi desenvolver um aplicativo nativo para Android, apenas com Kotlin e as bibliotecas do próprio sistema, praticando o serviço de triagem de chamadas, permissões em tempo de execução e persistência simples de dados no aparelho.

O objetivo principal foi praticar lógica de programação em um projeto com regra de negócio real: contagem de ligações por número dentro de uma janela de tempo, que o usuário configura.

---

## Funcionalidades

- **Bloqueio de números desconhecidos** - ligações de quem não está nos contatos são rejeitadas na primeira tentativa.
- **Liberação por insistência** - se o mesmo número ligar a quantidade de vezes escolhida dentro do tempo escolhido, a chamada toca normalmente.
- **Regra configurável** - você define quantas ligações e em quantos minutos.
- **Contatos sempre liberados** - quem está na agenda nunca é bloqueado.
- **Pausa com um toque** - o botão da tela ativa e desativa o bloqueio, sem precisar mexer nas configurações do Android.
- **Indicador de status** - a tela mostra se o bloqueio está ativo ou o que falta permitir.
- **Histórico preservado** - as chamadas bloqueadas continuam aparecendo no histórico de chamadas do aparelho, sem notificação.
- **Limpeza automática** - o histórico de números com mais de 24 horas é apagado sozinho.
- **Tema claro e escuro** - segue o tema do sistema.
- **Ícone com tema** - o ícone acompanha o tema de ícones do sistema (Android 13 ou superior).
- **Sem internet** - o aplicativo não tem permissão de internet, então nenhum número sai do aparelho.
- **Dados salvos localmente** - as configurações ficam no aparelho e não entram nos backups do Android.

---

## Tecnologias

- Kotlin
- Android SDK (`CallScreeningService`, `RoleManager`, `ContactsContract` e `SharedPreferences`)
- Android Studio

---

## Como Usar

1. Abra o app **Triagem**.
2. Toque em **Ativar bloqueio**, permita o acesso aos contatos e escolha o Triagem como app de triagem de chamadas.
3. Defina quantas ligações do mesmo número liberam a chamada e em quantos minutos.
4. Toque em **Salvar**.
5. Confira se o indicador mostra **Bloqueio ativo**.
6. Para pausar o filtro, toque em **Desativar bloqueio**. Para voltar, toque em **Ativar bloqueio**.

Para testar, peça para alguém que não está nos seus contatos ligar duas vezes seguidas: a primeira é bloqueada e a segunda toca.

---

## Como Instalar

### Instalação direta (recomendada)

1. Acesse a página de [Releases](https://github.com/guilherm-xd/triagem/releases).
2. Baixe o APK disponível na versão mais recente.
3. Abra o arquivo no celular e autorize a instalação de aplicativos dessa origem, caso solicitado.
4. Abra o Triagem e configure as permissões necessárias.

### Executar pelo Android Studio

**Requisitos:** Android 10 ou superior (API 29) e [Android Studio](https://developer.android.com/studio) instalado no computador.

Clone o repositório:

```bash
git clone https://github.com/guilherm-xd/triagem.git
```

1. Abra a pasta `triagem` no Android Studio e aguarde a sincronização do Gradle.
2. No celular, ative a **Depuração USB** em **Configurações > Opções do desenvolvedor**. Se a opção não aparecer, toque 7 vezes em **Número da versão**, em **Sobre o telefone**.
3. Conecte o celular ao computador com o cabo e permita a depuração quando solicitado.
4. Escolha o celular na barra superior do Android Studio e clique em **Run**.

Para gerar um arquivo `.apk`, utilize **Build > Build Bundle(s) / APK(s) > Build APK(s)**. O arquivo será gerado na pasta `app/build/outputs/apk/`.

---

## Limitações

- Só funciona no Android. O iOS não permite que um aplicativo decida ao vivo se uma chamada passa ou não.
- Números ocultos (sem identificação) são sempre bloqueados, porque não dá para contar as repetições deles.
- Uma ligação importante de alguém que não está nos seus contatos cai na primeira tentativa e só toca na segunda.
- Números falsificados que imitam um contato seu ainda passam.
- O botão **Desativar bloqueio** pausa o filtro, mas o Triagem continua como app de triagem do celular, porque o Android não permite que um app abra mão disso sozinho. Para removê-lo de vez, escolha outro app em **Configurações > Apps > Apps padrão** ou desinstale o Triagem.
- Em alguns fabricantes, a otimização agressiva de bateria pode desligar o serviço. Se isso acontecer, desative a otimização para o Triagem.

---

## Aprendizados

Durante o desenvolvimento deste projeto foi possível aprender:

- Criação de um aplicativo Android nativo com Kotlin e Android Studio
- Funcionamento do `CallScreeningService` e dos papéis do sistema com `RoleManager`
- Pedido de permissões em tempo de execução
- Consulta à agenda de contatos com `ContactsContract`
- Persistência de dados simples com `SharedPreferences`
- Contagem de eventos dentro de uma janela de tempo
- Construção de interface por código, com tema claro e escuro
- Animação de cores com `ValueAnimator`
- Tratamento de permissão negada, com redirecionamento para as configurações do app
- Cuidados com privacidade: app sem internet, sem backup e com limpeza automática dos dados

---

## Autor
<img src="https://github.com/guilherm-xd.png?size=24" width="24" align="absmiddle"> [Guilherme Miranda Murillo](https://github.com/guilherm-xd)
