CREATE TABLE IF NOT EXISTS clientes(
    rut TEXT PRIMARY KEY,
    nombre TEXT NOT NULL,
    apellido TEXT NOT NULL,
    telefono TEXT NOT NULL,
    correo TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS membresias(
    codigo TEXT PRIMARY KEY,
    tipo TEXT NOT NULL,
    rut_cliente TEXT NOT NULL,
    entrenador INTEGER NOT NULL,
    estado TEXT NOT NULL,
    horario TEXT,
    dias_por_semana INTEGER,
    cuotas INTEGER,
    evaluacion_nutricional INTEGER,
    imagen TEXT,
    FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
);