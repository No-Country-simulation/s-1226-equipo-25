import re
import unicodedata


def normalizar_descripcion(texto: object) -> str:
    texto = str(texto).lower()
    texto = unicodedata.normalize("NFKD", texto)
    texto = "".join(c for c in texto if not unicodedata.combining(c))
    return re.sub(r"\\s+", " ", texto).strip()
