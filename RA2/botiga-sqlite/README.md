# Botiga Online amb CRUD, transaccions i descomptes (SQLite)

Aplicació de consola en Java que utilitza **JDBC** per gestionar una botiga online sobre una base de dades **SQLite**. És la mateixa aplicació que `botiga-online` (MySQL), adaptada a SQLite.

## Estructura

```text
botiga-sqlite/
├── lib/
│   └── sqlite-jdbc.jar               → Driver JDBC de SQLite
├── sql/
│   └── schema.sql                    → Creació de les taules i dades de prova
├── src/
│   ├── util/Connexio.java            → Connexió amb DriverManager.getConnection i creació de la BD
│   ├── model/                        → Classes POJO (Client, Producte, Comanda, LiniaComanda, Descompte)
│   ├── dao/                          → Accés a dades (ClientDAO, ProducteDAO, DescompteDAO, ComandaDAO, ConsultesDAO)
│   └── App.java                      → Menú principal
├── executar.sh                       → Compila i executa
└── README.md
```

## 1. Base de dades

No cal instal·lar cap servidor ni configurar cap usuari: la base de dades és el fitxer `botiga.db`.

El primer cop que s'executa l'aplicació, `Connexio.inicialitzar()` crea `botiga.db` i hi executa `sql/schema.sql` (taules `Clients`, `Productes`, `Comandes`, `LiniesComanda` i `Descomptes` i dades de prova). Per tornar a les dades inicials hi ha l'opció **7. Reiniciar la base de dades** del menú, o esborrar el fitxer `botiga.db`.

## 2. Compilar i executar

Des de la carpeta `botiga-sqlite`:

```bash
./executar.sh
```

o bé:

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp "bin:lib/sqlite-jdbc.jar" App
```

A Windows el separador del classpath és `;` en lloc de `:`.

## Canvis respecte a la versió MySQL

| MySQL | SQLite |
|-------|--------|
| `jdbc:mysql://localhost:3306/botiga` amb usuari i contrasenya | `jdbc:sqlite:botiga.db?foreign_keys=on` (sense usuari) |
| `INT AUTO_INCREMENT PRIMARY KEY` | `INTEGER PRIMARY KEY AUTOINCREMENT` |
| `ENUM('%','€')` | `TEXT CHECK (tipus IN ('%','€'))` |
| `CREATE DATABASE`, `USE`, `ENGINE = InnoDB` | No existeixen |
| Claus foranes sempre actives | S'han d'activar a cada connexió (`foreign_keys=on`) |
| `SELECT ... FOR UPDATE` | No existeix: SQLite bloqueja tot el fitxer quan una transacció escriu |
| Codis d'error 1451, 1062, 1452 | Codi 19 per a totes les restriccions; es mira el missatge (`FOREIGN KEY`, `UNIQUE`, `CHECK`) |

## Funcionalitats

### CRUD (Productes, Clients i Descomptes)

Cada DAO té els mètodes `inserir`, `llistar`, `cercarPerId`, `actualitzar` i `eliminar`. Totes les consultes fan servir `PreparedStatement` amb paràmetres `?`, i les connexions es tanquen amb `try-with-resources`.

Si s'intenta eliminar un client o un producte que ja té comandes, SQLite no ho permet per la clau forana i l'aplicació mostra un missatge d'avís.

### Creació de comandes amb transacció

`ComandaDAO.crearComanda()` desactiva l'auto-commit i fa:

1. Comprovar l'estoc de cada producte (`SELECT`).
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
