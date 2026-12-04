# Botiga Online amb CRUD, transaccions i descomptes

Aplicació de consola en Java que utilitza **JDBC** per gestionar una botiga online sobre una base de dades **MySQL**.

## Estructura

```text
botiga-online/
├── lib/
│   └── mysql-connector-j-9.1.0.jar   → Driver JDBC de MySQL
├── sql/
│   └── schema.sql                    → Creació de la BD, taules i dades de prova
├── src/
│   ├── util/Connexio.java            → Connexió amb DriverManager.getConnection
│   ├── model/                        → Classes POJO (Client, Producte, Comanda, LiniaComanda, Descompte)
│   ├── dao/                          → Accés a dades (ClientDAO, ProducteDAO, DescompteDAO, ComandaDAO, ConsultesDAO)
│   └── App.java                      → Menú principal
└── README.md
```

## 1. Importar la base de dades

```bash
mysql -u root -p < sql/schema.sql
```

L'script crea la base de dades `botiga`, les taules `Clients`, `Productes`, `Comandes`, `LiniesComanda` i `Descomptes`, i insereix les dades de prova. Es pot tornar a executar per deixar la BD com al principi.

## 2. Configurar l'usuari

Per defecte `Connexio.java` es connecta a `jdbc:mysql://localhost:3306/botiga` amb l'usuari `usuari` i la contrasenya `contrasenya`. Per no escriure la contrasenya real al codi, es pot canviar amb variables d'entorn:

```bash
export BOTIGA_USER=root
export BOTIGA_PASSWORD=la_teva_contrasenya
# opcional: export BOTIGA_URL=jdbc:mysql://localhost:3306/botiga
```

## 3. Compilar i executar

Des de la carpeta `botiga-online`:

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp "bin:lib/mysql-connector-j-9.1.0.jar" App
```

A Windows el separador del classpath és `;` en lloc de `:`.

## Funcionalitats

### CRUD (Productes, Clients i Descomptes)

Cada DAO té els mètodes `inserir`, `llistar`, `cercarPerId`, `actualitzar` i `eliminar`. Totes les consultes fan servir `PreparedStatement` amb paràmetres `?`, i les connexions es tanquen amb `try-with-resources`.

Si s'intenta eliminar un client o un producte que ja té comandes, MySQL no ho permet per la clau forana i l'aplicació mostra un missatge d'avís.

### Creació de comandes amb transacció

`ComandaDAO.crearComanda()` desactiva l'auto-commit i fa:

1. Comprovar l'estoc de cada producte (`SELECT ... FOR UPDATE`).
2. Decrementar l'estoc (`UPDATE ... WHERE estoc >= ?`).
3. Inserir el registre a `Comandes`.
4. Inserir les línies a `LiniesComanda` amb el preu unitari del moment.
5. Calcular el total i desar-lo.

Si alguna operació falla (per exemple, estoc insuficient o un producte que no existeix) es fa `rollback()` i no es guarda res.

### Descomptes amb savepoint

Després d'inserir les línies es crea el savepoint `DespresLinies` i s'intenten aplicar els descomptes de la taula `Descomptes`:

- `%` → percentatge sobre el preu del producte.
- `€` → import que es resta a cada unitat.

Si un descompte no és vàlid (percentatge més gran que 100, import més gran que el preu…), es fa `rollback(despresLinies)`: la comanda es conserva però es guarda **sense descompte**. Al final es fa `commit()`.

```text
setAutoCommit(false)
  ↓
Comprovar i decrementar estoc
  ↓
INSERT INTO Comandes / INSERT INTO LiniesComanda
  ↓
SAVEPOINT DespresLinies
  ↓
Aplicar descomptes
  ├─ OK    → total amb descompte
  └─ ERROR → ROLLBACK TO DespresLinies (total sense descompte)
  ↓
COMMIT
```

### Consultes amb JOIN

`ConsultesDAO` té dues consultes:

- **Comandes d'un client**: uneix `Comandes`, `Clients`, `LiniesComanda` i `Productes` i mostra cada comanda amb les seves línies.
- **Totals de les comandes**: mostra per a cada comanda el subtotal de les línies, el descompte aplicat i el total final.

## Proves recomanades

Amb les dades de prova:

| Prova | Què passa |
|-------|-----------|
| Client 1 compra 2 Ratolins i 1 Pantalla | Total sense descompte 159,98 € → amb descompte 135,98 € |
| Client 2 compra 99 Teclats | Estoc insuficient → `rollback()` i l'estoc no canvia |
| Afegir un descompte de 150 % al Teclat i comprar-ne 2 | Error al descompte → `rollback(savepoint)` i total 59,98 € |
