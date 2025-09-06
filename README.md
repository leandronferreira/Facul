# City Events Console (Java, OOP)

Console app em Java para **cadastro e notificação de eventos** na cidade do usuário.

## Como executar
```bash
# 1) Ir até a pasta src e compilar
cd src
javac $(find . -name "*.java")

# 2) Executar
java app.App
```

> Requisitos: Java 17+ (funciona em versões recentes).

## Arquivos de dados
- `events.data`: persistência dos eventos (carregado na inicialização e salvo ao sair).
- `user.data`: persistência do perfil do usuário (nome, e-mail, cidade, telefone).

O sistema cria **eventos de exemplo** automaticamente caso `events.data` não exista.

## Funcionalidades (mapeamento dos requisitos)
- Paradigma **orientado a objetos** (classes `User`, `Event`, `Category`, serviços e repositórios).
- **Console** interativo com menu.
- **Cadastro de usuário** (mínimo 3 atributos: nome, e-mail, cidade; inclui telefone opcional).
- **Cadastro de eventos** com atributos obrigatórios: **nome, endereço, categoria, horário (início e fim), descrição, cidade**.
- **Categorias definidas**: `FESTA`, `ESPORTE`, `SHOW`, `CULTURAL`, `FEIRA`, `TECNOLOGIA`, `OUTROS`.
- **Listagem/consulta** de eventos (ordenados por horário).
- **Confirmar participação** e **cancelar participação**; também listar "meus eventos".
- **Notificação**: ao iniciar, mostra eventos **ocorrendo agora na cidade do usuário**.
- **Status temporal**: indica se um evento está `[OCORRENDO]` ou `[JÁ OCORREU]` e lista próximos 48h.
- **Persistência**: salva e carrega de `events.data` (e `user.data`).

## Diagrama de classes (Mermaid)
> Visualize no GitHub (preview de Mermaid) ou em https://mermaid.live

```mermaid
classDiagram
    direction LR
    class App

    class Menu{
      -Scanner scanner
      -EventService eventService
      -UserService userService
      +start()
    }

    class EventService{
      -EventRepository repo
      +loadFromDisk()
      +saveToDisk()
      +addEvent(e: Event)
      +listAllSorted(): List~Event~
      +listOngoing(): List~Event~
      +listOngoingInCity(city: String): List~Event~
      +listUpcomingHours(h:int): List~Event~
      +listPast(): List~Event~
      +findById(id:String): Optional~Event~
      +confirmParticipation(e:Event,email:String)
      +cancelParticipation(e:Event,email:String)
      +listByParticipant(email:String): List~Event~
    }

    class UserService{
      -UserRepository repo
      +loadFromDisk()
      +saveToDisk()
      +getUser(): Optional~User~
      +setUser(User)
    }

    class EventRepository{
      -Map~String,Event~ data
      +save()
      +load()
    }

    class UserRepository{
      -User user
      +save()
      +load()
    }

    class Event{
      +id:String
      +name:String
      +address:String
      +city:String
      +category:Category
      +start:LocalDateTime
      +end:LocalDateTime
      +description:String
      +participants:Set~String~
      +isOngoing(): boolean
      +isPast(): boolean
    }

    class User{
      +name:String
      +email:String
      +city:String
      +phone:String
    }

    enum Category{
      FESTA; ESPORTE; SHOW; CULTURAL; FEIRA; TECNOLOGIA; OUTROS
    }

    App --> Menu
    Menu --> EventService
    Menu --> UserService
    EventService --> EventRepository
    UserService --> UserRepository
    EventRepository --> Event
    Event --> Category
```
