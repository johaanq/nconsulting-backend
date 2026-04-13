package com.nconsulting.nconsultingbackend.shared.infrastructure.bootstrap;

import com.nconsulting.nconsultingbackend.iam.domain.model.IamRoleNames;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUser;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUserProfile;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.Role;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.IamUserProfileRepository;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.IamUserRepository;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.RoleRepository;
import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.CreateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketCategoryCodes;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import com.nconsulting.nconsultingbackend.tickets.domain.services.TicketCommandService;
import com.nconsulting.nconsultingbackend.tickets.infrastructure.persistence.jpa.repositories.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Seeder único: roles Scrum IAM, usuarios demo, tickets de ejemplo con categorías del producto.
 * <p>
 * {@code application.seed.reset-on-startup=true} vacía tickets + IAM y vuelve a sembrar (solo desarrollo).
 */
@Component
@Profile("!test")
public class NConsultingDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(NConsultingDataSeeder.class);

    /** Categorías de producto alineadas con {@link TicketCategoryCodes}. */
    private static final String[] SEED_CATEGORY_CODES = {
            TicketCategoryCodes.BUG,
            TicketCategoryCodes.FEATURE,
            TicketCategoryCodes.IMPROVEMENT,
            TicketCategoryCodes.TECH_DEBT,
            TicketCategoryCodes.SUPPORT,
            TicketCategoryCodes.DOCS,
            TicketCategoryCodes.OTHER,
    };

    private static final String[] SEED_EPICS = {
            "Infraestructura",
            "Portal empleados",
            "Soporte en sitio",
            "Producto",
            "DevOps",
            "Identidad y permisos",
            "Calidad técnica",
    };

    private final RoleRepository roleRepository;
    private final IamUserRepository iamUserRepository;
    private final IamUserProfileRepository iamUserProfileRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;
    private final TicketCommandService ticketCommandService;

    @PersistenceContext
    private EntityManager entityManager;

    private final boolean resetOnStartup;

    public NConsultingDataSeeder(
            RoleRepository roleRepository,
            IamUserRepository iamUserRepository,
            IamUserProfileRepository iamUserProfileRepository,
            TicketRepository ticketRepository,
            PasswordEncoder passwordEncoder,
            TicketCommandService ticketCommandService,
            @Value("${application.seed.reset-on-startup:false}") boolean resetOnStartup
    ) {
        this.roleRepository = roleRepository;
        this.iamUserRepository = iamUserRepository;
        this.iamUserProfileRepository = iamUserProfileRepository;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
        this.ticketCommandService = ticketCommandService;
        this.resetOnStartup = resetOnStartup;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (resetOnStartup) {
            wipeAllApplicationData();
        }

        if (iamUserRepository.count() == 0) {
            seedIam();
        } else {
            log.info("[Seed] IAM: ya existen usuarios; no se insertan cuentas demo.");
        }

        if (ticketRepository.count() == 0) {
            seedTickets();
        } else {
            log.info("[Seed] Tickets: ya hay datos; no se insertan ítems demo.");
        }
    }

    /**
     * Orden seguro de borrado: tickets → unión user_roles → perfiles → usuarios → roles.
     */
    private void wipeAllApplicationData() {
        log.warn("[Seed] RESET activo: eliminando tickets e IAM (incl. usuarios y roles).");
        ticketRepository.deleteAllInBatch();
        entityManager.createNativeQuery("DELETE FROM iam_user_roles").executeUpdate();
        entityManager.flush();
        iamUserProfileRepository.deleteAllInBatch();
        iamUserRepository.deleteAllInBatch();
        roleRepository.deleteAllInBatch();
        entityManager.flush();
        entityManager.clear();
        log.warn("[Seed] RESET completado; se insertará datos demo en esta misma transacción.");
    }

    private void seedIam() {
        Role admin = ensureRole(IamRoleNames.ADMIN);
        Role po = ensureRole(IamRoleNames.PRODUCT_OWNER);
        Role sm = ensureRole(IamRoleNames.SCRUM_MASTER);
        Role dev = ensureRole(IamRoleNames.DEVELOPER);
        Role stakeholder = ensureRole(IamRoleNames.STAKEHOLDER);

        saveUserWithProfile(
                "admin",
                "admin123",
                "Administrador Sistema",
                "admin@nconsulting.local",
                "+51 999 000 001",
                "TI",
                admin,
                po
        );
        saveUserWithProfile(
                "operador",
                "operador123",
                "Desarrollador equipo",
                "operador@nconsulting.local",
                "+51 999 000 002",
                "Desarrollo",
                dev
        );
        saveUserWithProfile(
                "scrum_master",
                "sm123",
                "Scrum Master demo",
                "sm@nconsulting.local",
                "+51 999 000 003",
                "Agilidad",
                sm
        );
        saveUserWithProfile(
                "product_owner",
                "po123",
                "Product Owner demo",
                "po@nconsulting.local",
                "+51 999 000 004",
                "Producto",
                po
        );
        saveUserWithProfile(
                "stakeholder",
                "sh123",
                "Stakeholder demo",
                "stakeholder@nconsulting.local",
                null,
                "Negocio",
                stakeholder
        );

        log.info(
                "[Seed] IAM: roles Scrum + 5 cuentas (admin/admin123, operador/operador123, "
                        + "scrum_master/sm123, product_owner/po123, stakeholder/sh123)."
        );
    }

    private Role ensureRole(String name) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name)));
    }

    private void saveUserWithProfile(
            String username,
            String rawPassword,
            String fullName,
            String email,
            String phone,
            String department,
            Role... roles
    ) {
        IamUser u = new IamUser();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setEnabled(true);
        for (Role r : roles) {
            u.getRoles().add(r);
        }
        u = iamUserRepository.save(u);

        IamUserProfile p = new IamUserProfile();
        p.setUser(u);
        p.setFullName(fullName);
        p.setEmail(email);
        p.setPhone(phone);
        p.setDepartment(department);
        iamUserProfileRepository.save(p);
    }

    private void seedTickets() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int created = 0;

        /*
         * 1) Entre 5 y 10 ítems por categoría.
         * 2) Por cada prioridad, un objetivo aleatorio entre 5 y 10; se insertan ítems hasta
         *    alcanzarlo si el conteo actual es inferior (si ya hay más, no se recorta).
         */
        for (String category : SEED_CATEGORY_CODES) {
            int n = rng.nextInt(5, 11);
            for (int i = 0; i < n; i++) {
                createSeededTicket(category, randomPriority(rng), rng);
                created++;
            }
        }

        for (TicketPriority priority : TicketPriority.values()) {
            int target = rng.nextInt(5, 11);
            while (ticketRepository.countByPriority(priority) < target) {
                String cat = SEED_CATEGORY_CODES[rng.nextInt(SEED_CATEGORY_CODES.length)];
                createSeededTicket(cat, priority, rng);
                created++;
            }
        }

        log.info(
                "[Seed] Tickets: {} ítems (5-10 por categoría; objetivo 5-10 por prioridad si faltaba carga).",
                created
        );
    }

    private static TicketPriority randomPriority(ThreadLocalRandom rng) {
        TicketPriority[] values = TicketPriority.values();
        return values[rng.nextInt(values.length)];
    }

    private void createSeededTicket(String category, TicketPriority priority, ThreadLocalRandom rng) {
        String title = buildSeedTitle(category, rng);
        TicketStatus status = randomStatus(rng);
        Integer storyPoints = rng.nextInt(0, 4) == 0 ? null : rng.nextInt(1, 14);
        LocalDate dueDate =
                rng.nextInt(0, 3) == 0
                        ? null
                        : LocalDate.now().plusDays(rng.nextInt(-5, 120));
        String epic = SEED_EPICS[rng.nextInt(SEED_EPICS.length)];

        ticketCommandService.create(
                new CreateTicketCommand(
                        title,
                        "Ítem de prueba generado por el seeder NConsulting.",
                        priority,
                        status,
                        category,
                        null,
                        storyPoints,
                        epic,
                        dueDate
                )
        );
    }

    private static TicketStatus randomStatus(ThreadLocalRandom rng) {
        int r = rng.nextInt(100);
        if (r < 40) {
            return TicketStatus.OPEN;
        }
        if (r < 62) {
            return TicketStatus.IN_PROGRESS;
        }
        if (r < 80) {
            return TicketStatus.IN_REVIEW;
        }
        return TicketStatus.CLOSED;
    }

    private static String buildSeedTitle(String category, ThreadLocalRandom rng) {
        int n = rng.nextInt(1, 9999);
        return switch (category) {
            case TicketCategoryCodes.BUG -> pick(
                    rng,
                    "Error en login SSO #" + n,
                    "Timeout en API de facturación #" + n,
                    "Regresión en filtro de tickets #" + n
            );
            case TicketCategoryCodes.FEATURE -> pick(
                    rng,
                    "Nuevo informe de backlog #" + n,
                    "Exportar backlog a CSV #" + n,
                    "Notificaciones por correo #" + n
            );
            case TicketCategoryCodes.IMPROVEMENT -> pick(
                    rng,
                    "Mejorar tiempos de carga #" + n,
                    "Accesibilidad en formularios #" + n,
                    "Atajos de teclado en tablero #" + n
            );
            case TicketCategoryCodes.TECH_DEBT -> pick(
                    rng,
                    "Tests de integración faltantes #" + n,
                    "Extraer servicio de estadísticas #" + n,
                    "Índices en consultas de listado #" + n
            );
            case TicketCategoryCodes.SUPPORT -> pick(
                    rng,
                    "Consulta licencias Office #" + n,
                    "Reset de contraseña VPN #" + n,
                    "Incidencia impresora sede #" + n
            );
            case TicketCategoryCodes.DOCS -> pick(
                    rng,
                    "Actualizar README despliegue #" + n,
                    "Runbook de incidentes #" + n,
                    "Diagrama de arquitectura #" + n
            );
            case TicketCategoryCodes.OTHER -> pick(
                    rng,
                    "Parche seguridad pendiente #" + n,
                    "Inventario equipos call center #" + n,
                    "Revisión proveedor cloud #" + n
            );
            default -> "Ticket demo #" + n;
        };
    }

    private static String pick(ThreadLocalRandom rng, String a, String b, String c) {
        return switch (rng.nextInt(3)) {
            case 0 -> a;
            case 1 -> b;
            default -> c;
        };
    }
}
