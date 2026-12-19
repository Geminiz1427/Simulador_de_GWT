Se realizó uso de IA principalmente para consultas.
1er commit:
- Esquema general y que genere los .csv para datos válidos e invalidos.
- El .gitattributes.
- Pedir posibles funciones hash distintas del ya visto en el curso.
- Identificar posibles incoherencias o preguntar si cubria todos los casos posibles, o casos límites.
- Sugerencias para usar, como el uso de & y ^.
- Consultas acerca de operaciones "bit a bit" como & y ^.
- Que escriba la mayor parte del caso de prueba TestMain.java.
2do commit:
- Organización de mis códigos y recomendación de interfaces como EntryQueue y Agenda. Que siendo honesto no se me habia ocurrido.
- Nuevamente pedí ayuda para TestMain.java
3er commit:
- Sugerencias como: escribir mi excepcion(busqué lo mínimo necesario para aplicar).
- Que genere los .csv(carpeta golden).
- A entender un error pues al ejecutar "bash test.sh" resultaba en Ok las 13 semanas, sin embargo resultaba falla en E2E: "FALLA E2E: demo_prioridad/broadcasts.csv: difiere.". Al consultar el error, leí que el error podria ser un salto de linea y, efectivamente habia un .csv que terminaba con doble salto de linea: tests/golden/demo_prioridad/stats.csv. 
4to commit:
- Configuration.json
-