# Manual de usuario

## Glamour & Style

Este manual describe las funciones disponibles para los perfiles de cliente, estilista y administrador.

## 1. Ingreso y registro

1. Abre la dirección de la aplicación indicada por quien la instaló. En desarrollo local es `http://localhost:5173`.
2. Ingresa con tu **usuario** y contraseña. El acceso se realiza con el nombre de usuario, no con el correo electrónico.
3. El sistema abre el panel correspondiente al rol de la cuenta.
4. Para salir, selecciona **Cerrar sesión** en la barra superior.

### Crear una cuenta de cliente

1. En la pantalla de ingreso, selecciona **¿No tienes cuenta? Regístrate**.
2. Completa nombres, apellidos, correo, teléfono, usuario y contraseña.
3. Selecciona **Registrarme**. Al confirmar el registro, volverás a la pantalla de ingreso.

El registro público crea cuentas con el rol **CLIENTE**. Las cuentas de administrador y estilista las crea un administrador.

## 2. Cliente

El panel del cliente muestra su nombre y permite cambiar la foto de perfil. Usa **Cambiar foto** para elegir una imagen.

### Agendar una cita

1. En **Servicios**, selecciona una categoría: **Cabello**, **Manos** o **Pies**.
2. Selecciona el servicio que deseas. Revisa su descripción, precio y duración.
3. En **Agendar cita**, elige fecha y hora. La hora se presenta en formato AM/PM.
4. Agrega observaciones o preferencias si lo necesitas.
5. Selecciona **Confirmar cita**. Revisa el resultado y la cita en **Mis citas**.

### Comprar en la tienda

1. Abre la pestaña **Tienda**.
2. Revisa el precio y las existencias disponibles del producto; selecciona **Agregar al carrito**.
3. En **Carrito**, usa **+** o **−** para ajustar unidades. **Eliminar** quita el producto.
4. Revisa subtotal, envío y total.
5. Selecciona el método de pago y pulsa **Confirmar compra**.
6. Al finalizar, verás el número de pedido, referencia, total y resumen. Las existencias se actualizan con la compra.

La compra es una **simulación académica**: no se solicitan datos de tarjeta ni se procesa un cobro real. Los logotipos de Visa y Mastercard son únicamente visuales.

### Generar la factura PDF

Después de una compra, selecciona **Generar factura PDF**. En la ventana de impresión del navegador, elige **Guardar como PDF**. El documento se identifica como factura electrónica simulada; no es un comprobante fiscal real.

## 3. Estilista

El panel muestra únicamente las citas asignadas a la estilista. También permite cambiar la foto de perfil.

1. Selecciona una cita en **Mis citas**.
2. Revisa en **Detalle de la cita** el nombre y la foto del cliente, servicio, fecha, hora, estado y observaciones.
3. Al terminar el servicio, selecciona **Finalizar proceso**.

La estilista consulta sus citas y puede marcarlas como finalizadas; no puede reasignarlas ni editar sus datos. Al finalizar, el estado cambia a **ATENDIDA** y puede consultarse desde el panel de administración.

## 4. Administrador

El panel cuenta con las pestañas **Usuarios**, **Citas** e **Inventario**.

### Gestionar usuarios

1. En **Usuarios**, completa el formulario **Crear usuario** y selecciona su rol.
2. Ingresa nombres, apellidos, correo y usuario. El teléfono y la URL de foto son opcionales.
3. Para una cuenta nueva, ingresa una contraseña de al menos 8 caracteres y selecciona **Crear usuario**.
4. En la lista, selecciona **Editar** para modificar los datos. Al editar, dejar la contraseña vacía conserva la contraseña actual.
5. Selecciona **Eliminar** para borrar una cuenta y confirma la acción.

El sistema no permite eliminar la cuenta con la que se inició sesión ni al último administrador activo. Una cuenta asociada a registros puede no ser eliminable.

### Gestionar citas

1. Abre **Citas** y localiza la cita.
2. Puedes asignar una estilista, cambiar el estado, fecha, hora u observaciones.
3. Selecciona **Guardar** para aplicar los cambios.
4. **Cancelar** marca la cita como cancelada.
5. **Eliminar cita** borra la cita permanentemente; requiere confirmación y no se puede deshacer.

Estados disponibles: **PENDIENTE**, **CONFIRMADA**, **ATENDIDA** y **CANCELADA**.

### Gestionar inventario

1. Abre **Inventario**.
2. Completa nombre, categoría, precio y stock. La descripción, imagen (URL) y estado activo también se pueden definir.
3. Selecciona **Agregar producto**. Para modificar un producto, usa **Editar** en la lista, cambia los campos y guarda.
4. Usa **Eliminar** para borrar un producto y confirma la acción.

El stock del inventario es el que se muestra en la tienda y se reduce al completar compras.

## 5. Si algo no funciona

- Comprueba que la aplicación esté conectada y que los servicios necesarios estén disponibles.
- Lee el mensaje mostrado en pantalla y vuelve a intentar solo después de confirmar si la operación se completó.
- Si una acción administrativa no se permite, verifica el rol de la cuenta y las restricciones descritas en este manual.
