"""Comprobaciones de empaquetado (Python estándar). Ejecutar desde la raíz."""
import json
import os
from pathlib import Path
import re
import sys
from urllib.request import urlopen
from zipfile import ZipFile
from urllib.error import URLError

def comprobar_url(origen):
    if not re.fullmatch(r"https://(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+[A-Za-z]{2,63}", origen):
        raise SystemExit("EUROTOLDO_API_URL debe ser el dominio HTTPS real, sin / final, ruta, puerto ni credenciales.")
    try:
        with urlopen(origen + "/health/ready", timeout=120) as r:
            if r.status != 200 or json.load(r).get("status") != "ok":
                raise SystemExit("La API no confirmó conexión a MongoDB.")
    except (OSError, ValueError) as e:
        raise SystemExit("No se pudo comprobar /health/ready: " + str(e))
    print("API y base de datos disponibles.")
def comprobar_jar(folder):
    with ZipFile(folder/"Eurotoldo.jar") as f:
        for path in ("ec/edu/espe/eurotoldo/view/EurotoldoApp.class",
                     "ec/edu/espe/eurotoldo/controller/ApiConfig.class",
                     "ec/edu/espe/eurotoldo/view/eurotoldo-panel-transparente-pequeno.png"):
            if path not in f.namelist(): raise SystemExit("Falta en el JAR: " + path)
        m=f.read("META-INF/MANIFEST.MF").decode().replace("\r\n","\n").replace("\n ","")
        if "Main-Class: ec.edu.espe.eurotoldo.view.EurotoldoApp" not in m: raise SystemExit("Main-Class incorrecta.")
        for path in ("com/google/gson/Gson.class", "com/formdev/flatlaf/FlatLaf.class",
                     "org/apache/commons/csv/CSVFormat.class"):
            if path not in f.namelist():
                raise SystemExit("Falta una dependencia dentro del JAR: " + path)
    print("JAR, splash y dependencias correctos.")
if __name__ == "__main__":
    if sys.argv[1:] == ["url"]: comprobar_url(os.environ.get("EUROTOLDO_API_URL",""))
    elif sys.argv[1:] == ["jar"]: comprobar_jar(Path("06Code/EurotoldoEventManagementSystem/EurotoldoEventManagementSystem/target/entrada"))
    else: raise SystemExit("Uso: python packaging/revisar.py url|jar")
