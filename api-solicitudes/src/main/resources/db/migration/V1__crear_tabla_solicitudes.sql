CREATE TABLE solicitudes.solicitudes (
   id                       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,   
   numero_documento_cliente VARCHAR(30)    NOT NULL,
   codigo_producto          VARCHAR(50)    NOT NULL,
   monto_inicial            NUMERIC(15, 2) NOT NULL,
   moneda                   VARCHAR(3)     NOT NULL,
   estado                   VARCHAR(15)    NOT NULL,
   motivo_rechazo           VARCHAR(255),
   fecha_creacion           TIMESTAMPTZ    NOT NULL,
   fecha_actualizacion      TIMESTAMPTZ    NOT NULL
);
