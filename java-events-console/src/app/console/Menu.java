package app.console;

import app.model.Category;
import app.model.Event;
import app.model.User;
import app.service.EventService;
import app.service.UserService;
import app.util.DateTimeUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

public class Menu {
    private final Scanner scanner = new Scanner(System.in);
    private final EventService eventService = new EventService();
    private final UserService userService = new UserService();

    public void start() {
        System.out.println("=== City Events Console ===");
        System.out.println("Carregando dados...");
        eventService.loadFromDisk();
        userService.loadFromDisk();

        ensureUserProfile();
        notifyNowEvents();

        while (true) {
            printMainMenu();
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1" -> showProfile();
                case "2" -> editProfile();
                case "3" -> createEvent();
                case "4" -> listAllEvents();
                case "5" -> listOngoing();
                case "6" -> listUpcoming();
                case "7" -> joinEvent();
                case "8" -> listMyEvents();
                case "9" -> cancelParticipation();
                case "10" -> listPast();
                case "11" -> {
                    eventService.saveToDisk();
                    userService.saveToDisk();
                    System.out.println("Dados salvos. Saindo...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void ensureUserProfile() {
        if (userService.getUser().isEmpty()) {
            System.out.println("Nenhum perfil de usuário encontrado. Vamos criar um.");
            System.out.print("Nome: ");
            String name = scanner.nextLine();
            System.out.print("E-mail (usado para confirmar presença): ");
            String email = scanner.nextLine();
            System.out.print("Cidade: ");
            String city = scanner.nextLine();
            System.out.print("Telefone (opcional): ");
            String phone = scanner.nextLine();
            userService.setUser(new User(name, email, city, phone));
            userService.saveToDisk();
        }
    }

    private void notifyNowEvents() {
        User user = userService.getUser().orElse(null);
        if (user == null) return;
        List<Event> now = eventService.listOngoingInCity(user.getCity());
        if (now.isEmpty()) {
            System.out.println("Nenhum evento ocorrendo AGORA em " + user.getCity() + ".");
        } else {
            System.out.println("Eventos ocorrendo AGORA em " + user.getCity() + ":");
            now.forEach(this::printEventLine);
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("=== MENU ===");
        System.out.println("1) Ver meu perfil");
        System.out.println("2) Editar meu perfil");
        System.out.println("3) Cadastrar novo evento");
        System.out.println("4) Listar todos os eventos (ordenados por horário)");
        System.out.println("5) Listar eventos ocorrendo agora");
        System.out.println("6) Listar próximos eventos (próximas 48h)");
        System.out.println("7) Confirmar participação em um evento");
        System.out.println("8) Ver meus eventos confirmados");
        System.out.println("9) Cancelar minha participação");
        System.out.println("10) Listar eventos já ocorridos");
        System.out.println("11) Salvar e sair");
        System.out.print("Escolha: ");
    }

    private void showProfile() {
        userService.getUser().ifPresentOrElse(u -> {
            System.out.println("Perfil:");
            System.out.println(" - Nome: " + u.getName());
            System.out.println(" - E-mail: " + u.getEmail());
            System.out.println(" - Cidade: " + u.getCity());
            System.out.println(" - Telefone: " + (u.getPhone() == null ? "" : u.getPhone()));
        }, () -> System.out.println("Nenhum perfil encontrado."));
    }

    private void editProfile() {
        User u = userService.getUser().orElse(new User());
        System.out.print("Nome [" + safe(u.getName()) + "]: ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) u.setName(name);
        System.out.print("E-mail [" + safe(u.getEmail()) + "]: ");
        String email = scanner.nextLine().trim();
        if (!email.isEmpty()) u.setEmail(email);
        System.out.print("Cidade [" + safe(u.getCity()) + "]: ");
        String city = scanner.nextLine().trim();
        if (!city.isEmpty()) u.setCity(city);
        System.out.print("Telefone [" + safe(u.getPhone()) + "]: ");
        String phone = scanner.nextLine().trim();
        if (!phone.isEmpty()) u.setPhone(phone);
        userService.setUser(u);
        userService.saveToDisk();
        System.out.println("Perfil atualizado.");
    }

    private String safe(String s) { return s == null ? "" : s; }

    private void createEvent() {
        try {
            System.out.println("=== Cadastro de Evento ===");
            System.out.print("Nome: ");
            String name = scanner.nextLine();
            System.out.print("Endereço: ");
            String address = scanner.nextLine();
            System.out.print("Cidade: ");
            String city = scanner.nextLine();
            System.out.print("Categoria " + Category.options() + ": ");
            String catStr = scanner.nextLine();
            Category category = Category.fromString(catStr);
            System.out.print("Início (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = DateTimeUtil.parse(scanner.nextLine());
            System.out.print("Fim (yyyy-MM-dd HH:mm): ");
            LocalDateTime end = DateTimeUtil.parse(scanner.nextLine());
            System.out.print("Descrição: ");
            String desc = scanner.nextLine();

            Event e = new Event(java.util.UUID.randomUUID().toString(), name, address, city, category, start, end, desc);
            eventService.addEvent(e);
            eventService.saveToDisk();
            System.out.println("Evento cadastrado com sucesso. ID: " + e.getId());
        } catch (Exception ex) {
            System.out.println("Erro ao cadastrar evento: " + ex.getMessage());
        }
    }

    private void listAllEvents() {
        List<Event> events = eventService.listAllSorted();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        System.out.println("Eventos (ordenados por horário):");
        events.forEach(this::printEventLine);
    }

    private void listOngoing() {
        List<Event> events = eventService.listOngoing();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento ocorrendo agora.");
            return;
        }
        System.out.println("Eventos ocorrendo agora:");
        events.forEach(this::printEventLine);
    }

    private void listUpcoming() {
        List<Event> events = eventService.listUpcomingHours(48);
        if (events.isEmpty()) {
            System.out.println("Nenhum evento nas próximas 48 horas.");
            return;
        }
        System.out.println("Próximos eventos (48h):");
        events.forEach(this::printEventLine);
    }

    private void listPast() {
        List<Event> events = eventService.listPast();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento anterior.");
            return;
        }
        System.out.println("Eventos já ocorridos:");
        events.forEach(this::printEventLine);
    }

    private void joinEvent() {
        System.out.print("Informe o ID do evento: ");
        String id = scanner.nextLine().trim();
        Optional<Event> opt = eventService.findById(id);
        if (opt.isEmpty()) {
            System.out.println("Evento não encontrado.");
            return;
        }
        User u = userService.getUser().orElse(null);
        if (u == null) { System.out.println("Crie um perfil primeiro."); return; }
        eventService.confirmParticipation(opt.get(), u.getEmail());
        eventService.saveToDisk();
        System.out.println("Participação confirmada para: " + opt.get().getName());
    }

    private void listMyEvents() {
        User u = userService.getUser().orElse(null);
        if (u == null) { System.out.println("Crie um perfil primeiro."); return; }
        List<Event> mine = eventService.listByParticipant(u.getEmail());
        if (mine.isEmpty()) {
            System.out.println("Você não confirmou presença em nenhum evento.");
            return;
        }
        System.out.println("Seus eventos confirmados:");
        mine.forEach(this::printEventLine);
    }

    private void cancelParticipation() {
        User u = userService.getUser().orElse(null);
        if (u == null) { System.out.println("Crie um perfil primeiro."); return; }
        System.out.print("Informe o ID do evento: ");
        String id = scanner.nextLine().trim();
        Optional<Event> opt = eventService.findById(id);
        if (opt.isEmpty()) {
            System.out.println("Evento não encontrado.");
            return;
        }
        eventService.cancelParticipation(opt.get(), u.getEmail());
        eventService.saveToDisk();
        System.out.println("Participação cancelada em: " + opt.get().getName());
    }

    private void printEventLine(Event e) {
        String flag = e.isOngoing() ? " [OCORRENDO]" : (e.isPast() ? " [JÁ OCORREU]" : "");
        System.out.printf("- ID: %s | %s | %s, %s | %s | %s -> %s%s%n",
                e.getId(),
                e.getName(),
                e.getAddress(),
                e.getCity(),
                e.getCategory(),
                DateTimeUtil.format(e.getStart()),
                DateTimeUtil.format(e.getEnd()),
                flag
        );
    }
}
