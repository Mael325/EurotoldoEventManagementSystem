#!/usr/bin/env bash
set -euo pipefail
src=$(cd -- "$(dirname -- "$0")" && pwd -P)
if ! command -v java >/dev/null; then
  echo 'Falta Java de escritorio 17 o superior. En Ubuntu/Mint: sudo apt install openjdk-17-jre'
  exit 1
fi
spec=$(java -XshowSettings:properties -version 2>&1 | sed -n 's/^[[:space:]]*java.specification.version = //p')
if ! [[ $spec =~ ^[0-9]+$ ]] || (( spec < 17 )); then echo 'Se requiere Java 17 o superior.'; exit 1; fi
if [[ ! -f "$src/Eurotoldo.jar" ]]; then echo 'Primero extrae todo el ZIP en una carpeta.'; exit 1; fi
dest="$HOME/.local/share/eurotoldo"
menu="${XDG_DATA_HOME:-$HOME/.local/share}/applications"
mkdir -p "$dest" "$menu"
install -m 0644 "$src/Eurotoldo.jar" "$dest/Eurotoldo.jar"
install -m 0755 "$src/abrir-linux.sh" "$dest/abrir-linux.sh"
install -m 0644 "$src/eurotoldo.png" "$dest/eurotoldo.png"
# Escribe el argumento Exec entre comillas según Desktop Entry; %% representa %.
execpath=$(printf '%s' "$dest/abrir-linux.sh" | sed 's/[\\"$`]/\\\\&/g;s/%/%%/g')
iconpath=$(printf '%s' "$dest/eurotoldo.png" | sed 's/\\/\\\\/g')
launcher="$menu/eurotoldo.desktop"
cat > "$launcher" <<DESKTOP
[Desktop Entry]
Type=Application
Name=Eurotoldo
Comment=Gestión de eventos
Exec="$execpath"
Icon=$iconpath
Terminal=false
Categories=Office;
DESKTOP
chmod 0755 "$launcher"
desktop=''
if command -v xdg-user-dir >/dev/null; then desktop=$(xdg-user-dir DESKTOP || true); fi
if [[ -z "$desktop" ]]; then
  for d in "$HOME/Escritorio" "$HOME/Desktop"; do
    if [[ -d "$d" ]]; then desktop=$d; break; fi
  done
fi
if [[ -n "$desktop" && "$desktop" != "$HOME" && -d "$desktop" ]]; then
  install -m 0755 "$launcher" "$desktop/eurotoldo.desktop"
  echo "Acceso copiado al escritorio: $desktop"
fi
echo 'Listo. Busca Eurotoldo en el menú de aplicaciones.'
echo "Para ver errores de inicio, ejecuta: \"$dest/abrir-linux.sh\""
