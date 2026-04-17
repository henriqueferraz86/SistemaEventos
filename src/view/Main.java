package view;

import controller.EventManager;
import model.Event;
import model.EventCategory;
import model.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final EventManager manager = new EventManager();
    private static User currentUser;
    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        manager.loadEvents();
        showWelcome();

        boolean running = true;
        while (running) {
            showMenu();
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> registerUser();
                case "2" -> selectUser();
                case "3" -> registerEvent();
                case "4" -> listEvents();
                case "5" -> participateInEvent();
                case "6" -> cancelParticipation();
                case "7" -> listCurrentEvents();
                case "8" -> listPastEvents();
                case "9" -> saveAndExit();
                default -> System.out.println("Opção inválida. Tente novamente.\n");
            }
        }
    }

    private static void showWelcome() {
        System.out.println("=== Sistema de Eventos da Cidade ===");
        System.out.println("Carregando eventos a partir de events.data...\n");
        if (manager.getEvents().isEmpty()) {
            System.out.println("Nenhum evento encontrado no arquivo.\n");
        } else {
            System.out.println("Eventos carregados: " + manager.getEvents().size() + "\n");
        }
    }

    private static void showMenu() {
        System.out.println("Menu:");
        System.out.println("1. Cadastrar usuário");
        System.out.println("2. Selecionar usuário");
        System.out.println("3. Cadastrar evento");
        System.out.println("4. Listar eventos");
        System.out.println("5. Participar de evento");
        System.out.println("6. Cancelar participação");
        System.out.println("7. Ver eventos em andamento");
        System.out.println("8. Ver eventos já ocorridos");
        System.out.println("9. Salvar e sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void registerUser() {
        System.out.println("\n--- Cadastro de usuário ---");
        System.out.print("Nome: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim().toLowerCase();
        System.out.print("Cidade: ");
        String city = scanner.nextLine().trim();
        if (name.isEmpty() || email.isEmpty() || city.isEmpty()) {
            System.out.println("Todos os campos são obrigatórios. Tente novamente.\n");
            return;
        }

        if (manager.findUserByEmail(email).isPresent()) {
            System.out.println("Já existe um usuário com esse email.\n");
            return;
        }

        User user = manager.addUser(name, email, city);
        currentUser = user;
        System.out.println("Usuário cadastrado com sucesso e selecionado: " + user.getName() + "\n");
    }

    private static void selectUser() {
        if (manager.getUsers().isEmpty()) {
            System.out.println("Nenhum usuário cadastrado. Cadastre um usuário primeiro.\n");
            return;
        }

        System.out.println("\n--- Selecionar usuário ---");
        for (int i = 0; i < manager.getUsers().size(); i++) {
            User user = manager.getUsers().get(i);
            System.out.println((i + 1) + ". " + user.getName() + " (" + user.getEmail() + ") - " + user.getCity());
        }
        System.out.print("Escolha o número do usuário: ");
        try {
            int selection = Integer.parseInt(scanner.nextLine().trim());
            if (selection < 1 || selection > manager.getUsers().size()) {
                System.out.println("Seleção inválida.\n");
                return;
            }
            currentUser = manager.getUsers().get(selection - 1);
            System.out.println("Usuário selecionado: " + currentUser.getName() + "\n");
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Use um número.\n");
        }
    }

    private static void registerEvent() {
        System.out.println("\n--- Cadastro de evento ---");
        System.out.print("Nome do evento: ");
        String name = scanner.nextLine().trim();
        System.out.print("Endereço: ");
        String address = scanner.nextLine().trim();
        System.out.println("Categorias disponíveis:");
        for (EventCategory category : EventCategory.values()) {
            System.out.println(category.ordinal() + 1 + ". " + category.getDisplayName());
        }
        System.out.print("Escolha a categoria: ");
        String categoryOption = scanner.nextLine().trim();
        int categoryIndex;
        try {
            categoryIndex = Integer.parseInt(categoryOption) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Categoria inválida.\n");
            return;
        }
        if (categoryIndex < 0 || categoryIndex >= EventCategory.values().length) {
            System.out.println("Categoria inválida.\n");
            return;
        }
        EventCategory category = EventCategory.values()[categoryIndex];

        System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
        String dateTimeInput = scanner.nextLine().trim();
        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(dateTimeInput, dateFormat);
        } catch (Exception e) {
            System.out.println("Formato de data inválido. Use dd/MM/yyyy HH:mm.\n");
            return;
        }

        System.out.print("Descrição: ");
        String description = scanner.nextLine().trim();
        if (name.isEmpty() || address.isEmpty() || description.isEmpty()) {
            System.out.println("Todos os campos são obrigatórios.\n");
            return;
        }

        manager.addEvent(name, address, category, dateTime, description);
        System.out.println("Evento cadastrado com sucesso.\n");
    }

    private static void listEvents() {
        System.out.println("\n--- Lista de eventos ---");
        List<Event> events = manager.getSortedEvents();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.\n");
            return;
        }
        printEventList(events);
        System.out.println();
    }

    private static void participateInEvent() {
        if (ensureUserSelected()) {
            System.out.println("\n--- Participar de evento ---");
            listEvents();
            System.out.print("Informe o ID do evento para participar: ");
            try {
                int eventId = Integer.parseInt(scanner.nextLine().trim());
                boolean result = manager.registerParticipation(eventId, currentUser.getEmail());
                if (result) {
                    System.out.println("Participação confirmada em '" + manager.getEventById(eventId).get().getName() + "'.\n");
                } else {
                    System.out.println("Evento não encontrado ou já estava participando.\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Use um número válido.\n");
            }
        }
    }

    private static void cancelParticipation() {
        if (ensureUserSelected()) {
            System.out.println("\n--- Cancelar participação ---");
            List<Event> events = manager.getEventsWithUserParticipation(currentUser.getEmail());
            if (events.isEmpty()) {
                System.out.println("Você não participa de nenhum evento no momento.\n");
                return;
            }
            printEventList(events);
            System.out.print("Informe o ID do evento para cancelar participação: ");
            try {
                int eventId = Integer.parseInt(scanner.nextLine().trim());
                boolean result = manager.cancelParticipation(eventId, currentUser.getEmail());
                if (result) {
                    System.out.println("Participação cancelada com sucesso.\n");
                } else {
                    System.out.println("Evento não encontrado ou você não estava participando.\n");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Use um número válido.\n");
            }
        }
    }

    private static void listCurrentEvents() {
        System.out.println("\n--- Eventos em andamento ---");
        List<Event> events = manager.getCurrentEvents();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento está ocorrendo no momento.\n");
            return;
        }
        printEventList(events);
        System.out.println();
    }

    private static void listPastEvents() {
        System.out.println("\n--- Eventos já ocorridos ---");
        List<Event> events = manager.getPastEvents();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento já ocorreu.\n");
            return;
        }
        printEventList(events);
        System.out.println();
    }

    private static boolean ensureUserSelected() {
        if (currentUser == null) {
            if (manager.getUsers().isEmpty()) {
                System.out.println("Nenhum usuário cadastrado. Cadastre um usuário primeiro.\n");
                return false;
            }
            System.out.println("Nenhum usuário selecionado. Selecione um usuário ou cadastre um novo.\n");
            return false;
        }
        return true;
    }

    private static void printEventList(List<Event> events) {
        for (Event event : events) {
            String status = event.isOngoing() ? "Em andamento" : event.isPast() ? "Já ocorreu" : "Agendado";
            String participantTag = currentUser != null && event.isUserParticipating(currentUser.getEmail()) ? "[Você participa] " : "";
            System.out.println("ID: " + event.getId() + " - " + participantTag + event.getName());
            System.out.println("  Categoria: " + event.getCategory().getDisplayName());
            System.out.println("  Endereço: " + event.getAddress());
            System.out.println("  Horário: " + event.getDateTime().format(dateFormat));
            System.out.println("  Descrição: " + event.getDescription());
            System.out.println("  Status: " + status);
            System.out.println("  Participantes confirmados: " + event.getParticipantCount());
            System.out.println("  Emails dos participantes: " + event.getParticipantSummary());
            System.out.println();
        }
    }

    private static void saveAndExit() {
        manager.saveEvents();
        System.out.println("Eventos salvos em events.data. Saindo...");
        System.exit(0);
    }
}
