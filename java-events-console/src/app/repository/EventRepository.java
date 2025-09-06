package app.repository;

import app.model.Category;
import app.model.Event;
import app.util.DateTimeUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EventRepository {
    private static final String FILE_NAME = "events.data";
    private final Map<String, Event> data = new LinkedHashMap<>();

    public Map<String, Event> getData() { return data; }

    public void save() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(FILE_NAME), StandardCharsets.UTF_8))) {
            for (Event e : data.values()) {
                String participants = String.join(",", e.getParticipants());
                pw.println(String.join("|",
                        escape(e.getId()),
                        escape(e.getName()),
                        escape(e.getAddress()),
                        escape(e.getCity()),
                        e.getCategory().name(),
                        DateTimeUtil.format(e.getStart()),
                        DateTimeUtil.format(e.getEnd()),
                        escape(e.getDescription()),
                        escape(participants)
                ));
            }
        } catch (Exception ex) {
            throw new RuntimeException("Falha ao salvar arquivo: " + ex.getMessage(), ex);
        }
    }

    public void load() {
        File f = new File(FILE_NAME);
        if (!f.exists()) {
            seed();
            save();
            return;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\|", -1);
                Event e = new Event();
                e.setId(unescape(parts[0]));
                e.setName(unescape(parts[1]));
                e.setAddress(unescape(parts[2]));
                e.setCity(unescape(parts[3]));
                e.setCategory(Category.valueOf(parts[4]));
                e.setStart(DateTimeUtil.parse(parts[5]));
                e.setEnd(DateTimeUtil.parse(parts[6]));
                e.setDescription(unescape(parts[7]));
                java.util.Set<String> participants = Arrays.stream(parts.length > 8 ? parts[8].split(",") : new String[0])
                        .filter(s -> !s.isBlank())
                        .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
                e.setParticipants(participants);
                data.put(e.getId(), e);
            }
        } catch (Exception ex) {
            throw new RuntimeException("Falha ao carregar arquivo: " + ex.getMessage(), ex);
        }
    }

    private void seed() {
        LocalDateTime now = LocalDateTime.now();
        add(sample("Feira de Tecnologia SP", "Av. Paulista, 1000", "São Paulo",
                Category.TECNOLOGIA, now.plusHours(4), now.plusHours(8),
                "Palestras e stands sobre inovação."));
        add(sample("Show no Parque", "Parque Ibirapuera, Portão 3", "São Paulo",
                Category.SHOW, now.minusHours(1), now.plusHours(2),
                "Apresentação ao ar livre."));
        add(sample("Corrida de Rua", "Largo da Batata", "São Paulo",
                Category.ESPORTE, now.plusDays(1).withHour(7).withMinute(0), now.plusDays(1).withHour(10).withMinute(0),
                "Prova 10K."));
        add(sample("Mostra Cultural", "Centro Cultural, Sala 2", "São Paulo",
                Category.CULTURAL, now.minusDays(2), now.minusDays(2).plusHours(3),
                "Cinema e debate."));
    }

    private void add(Event e) { data.put(e.getId(), e); }

    private Event sample(String name, String address, String city, Category c, LocalDateTime start, LocalDateTime end, String desc) {
        return new Event(java.util.UUID.randomUUID().toString(), name, address, city, c, start, end, desc);
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("|", "\\|");
    }

    private String unescape(String s) {
        return s.replace("\\|", "|").replace("\\\\", "\\").replace("\\", "\");
    }
}
