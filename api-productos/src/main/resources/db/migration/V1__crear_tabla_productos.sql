CREATE TABLE productos.productos (
   id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
   codigo                VARCHAR(50)    NOT NULL,
   nombre                VARCHAR(120)   NOT NULL,
   tipo                  VARCHAR(50)    NOT NULL,
   descripcion           TEXT,
   tasa_interes_anual    NUMERIC(5, 2)  NOT NULL,
   monto_minimo_apertura NUMERIC(15, 2) NOT NULL,
   moneda                VARCHAR(3)     NOT NULL,
   estado                VARCHAR(10)    NOT NULL DEFAULT 'ACTIVO',
   fecha_creacion        TIMESTAMPTZ    NOT NULL,
   fecha_actualizacion   TIMESTAMPTZ    NOT NULL,
   CONSTRAINT uk_productos_codigo UNIQUE (codigo)
);
