# Proyecto Reservas Pádel
Proyecto DAM – Sistema de gestión de reservas de pistas de pádel.

En este repositorio se incluye la versión final del proyecto intermodular de DAM correspondiente a la **entrega final (100%)**.

Se entrega el pdf con el contenido final de la memoria del proyecto: **Memoria_TFG.pdf**

El contenido del repositorio se organiza en las siguientes carpetas:

- **MySQL**: contiene los scripts SQL utilizados para la creación de la base de datos, las tablas y la inserción de datos de prueba. Incluye toda la estructura necesaria para la inicialización completa del sistema.

- **Java**: incluye el código fuente del proyecto, con las clases modelo, las clases DAO, la lógica del sistema, el manejo de tarifas, la interfaz gráfica realizada con Java Swing y la clase `Main` utilizada para la ejecución y pruebas del programa.

- **lib**: contiene el archivo `mysql-connector.jar` necesario para establecer la conexión entre la aplicación Java y la base de datos MySQL mediante JDBC.

- **db.properties**: contiene la configuración de conexión a la base de datos. Las credenciales utilizadas son de ejemplo para evitar exponer información sensible.

El proyecto se encuentra completamente funcional e integra la gestión de usuarios, pistas, reservas, tarifas y pagos. Además, incorpora validaciones en la lógica de negocio como el control de solapamiento de reservas y el cálculo automático de tarifas según distintos criterios.

Esta versión final corrige y completa los aspectos pendientes de entregas anteriores, tanto a nivel de funcionalidad como de documentación.
