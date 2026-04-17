# Sistema de Eventos em Java

Este é um projeto em Java que implementa um sistema de cadastro e notificação de eventos para a cidade.

## Estrutura do projeto

- `src/view/Main.java` - classe principal com menu de console e fluxo do programa
- `src/model/Event.java` - representa um evento
- `src/model/EventCategory.java` - categorias de eventos
- `src/controller/EventManager.java` - gerencia eventos, participantes e persistência
- `src/model/User.java` - representa um usuário

## Funcionalidades

- Cadastro de usuário com nome, email e cidade
- Cadastro de evento com nome, endereço, categoria, horário e descrição
- Visualização de eventos cadastrados
- Participação e cancelamento de participação em eventos
- Listagem de eventos em andamento e já ocorridos
- Ordenação de eventos por horário
- Persistência em arquivo `events.data`
- Carregamento automático de eventos ao iniciar o programa

## Como compilar

Abra um terminal no diretório do projeto e execute:

```bat
cd "c:\Users\henri\Documents\SistemaEventos"
javac src\controller\*.java src\model\*.java src\view\*.java
```

> Se o comando `javac` não for reconhecido, adicione `C:\Program Files\Java\jdk-21.0.10\bin` ao `PATH` do sistema ou abra um novo terminal após instalar o JDK.

> Certifique-se de que o JDK está instalado e que o `javac` esteja disponível no `PATH`.

## Como executar

Após compilar, execute:

```bat
java -cp src view.Main
```

## Como usar

1. Cadastre um usuário
2. Selecione um usuário
3. Cadastre eventos
4. Liste eventos
5. Participe ou cancele participação
6. Confira eventos em andamento ou já ocorridos
7. Salve e saia para gravar `events.data`

## Arquivo de dados

- O programa salva os eventos em `events.data`
- Ao iniciar, os eventos são carregados automaticamente se o arquivo existir

## Observação

O projeto foi feito para execução em console e segue orientação a objetos básica. Se quiser, posso também adicionar um arquivo `events.data` de exemplo ou aprimorar a estrutura do menu."}