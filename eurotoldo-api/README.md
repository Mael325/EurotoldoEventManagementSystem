# API de Eurotoldo

La aplicación Java se conecta a MongoDB Atlas mediante esta API. El servidor debe estar activo antes de iniciar sesión en Eurotoldo.

## Preparación en Windows

Abra PowerShell dentro de la carpeta `eurotoldo-api` y ejecute:

```powershell
npm install
Copy-Item .env.example .env
notepad .env
```

En `.env`, reemplace los valores de ejemplo con la dirección de MongoDB Atlas, el nombre de la base y una clave JWT. Este archivo contiene datos privados, está excluido de Git y debe compartirse con el equipo por un medio seguro.

```dotenv
MONGO_URI=mongodb+srv://USUARIO:CONTRASENA@CLUSTER/?retryWrites=true&w=majority
DB_NAME=EurotoldoDB
PORT=3000
JWT_SECRET=UNA_CLAVE_PRIVADA_LARGA
```

## Inicio diario y presentación

```powershell
cd "$HOME\Desktop\EurotoldoEventManagementSystem\eurotoldo-api"
npm start
```

No cierre esa terminal. La salida correcta muestra primero la preparación de las colecciones y luego:

```text
Conectado a MongoDB: EurotoldoDB
API ejecutándose en http://localhost:3000
```

Compruebe la conexión en el navegador con `http://localhost:3000`. Después abra el proyecto Java en NetBeans y ejecútelo. La pantalla de inicio de sesión también muestra el estado de la API y MongoDB.

## Verificaciones

```powershell
npm test
node --check .\server.js
```

MongoDB Compass es opcional: sirve para observar las colecciones y documentos, pero la aplicación no necesita que Compass permanezca abierto.
