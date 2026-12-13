CREATE TABLE tutores
(
    rut             varchar(12) primary key,
    nombre_completo varchar(100) not null,
    telefono        varchar(9)   not null
);

create table mascotas
(
    codigo_ficha       varchar(8) primary key,
    tipo_mascota       varchar(20)   not null,
    nombre             varchar(60)   not null,
    edad_meses         int           not null,
    peso_kg            numeric(5, 2) not null,
    estado             varchar(20)   not null,
    costo_atencion     int           not null,
    tutor_rut          varchar(12)   not null,
    raza_tamano        varchar(20),
    vacuna_antirrabica BOOLEAN,
    estilo_vida        varchar(20),
    esterilizado       BOOLEAN,
    especie_ave        varchar(20),
    jaula_propia       BOOLEAN,
    foreign key (tutor_rut) references tutores (rut)
);

INSERT INTO tutores
VALUES ('19876543-2', 'Camila Soto Rojas', '987654321');
INSERT INTO tutores
VALUES ('15432198-K', 'Matías Herrera Díaz', '912345678');

INSERT INTO mascotas
VALUES ('VET-1001', 'PERRO', 'Rocky', 24, 28.50, 'Ingresado', 25000, '19876543-2', 'Grande', true, NULL, NULL, NULL,
        NULL);
INSERT INTO mascotas
VALUES ('VET-1002', 'GATO', 'Michi', 14, 4.20, 'En Consulta', 25000, '19876543-2', NULL, NULL, 'Outdoor', false, NULL,
        NULL);
INSERT INTO mascotas
VALUES ('VET-1003', 'AVE_EXOTICA', 'Kiko', 36, 0.45, 'Listo para Alta', 28000, '15432198-K', NULL, NULL, NULL, NULL,
        'Loro', true);