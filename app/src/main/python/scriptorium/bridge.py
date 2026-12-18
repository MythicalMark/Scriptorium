"""Funkcije koje poziva Kotlin. Uvijek vraćaju JSON string: {"ok": bool, ...}."""
import json

from .guardrails import GuardrailError
from .providers import LLMError
from .service import StudyMaterialService

_service = StudyMaterialService()


def _run(fn):
    try:
        return json.dumps({"ok": True, "data": fn()}, ensure_ascii=False)
    except (GuardrailError, LLMError) as e:
        return json.dumps({"ok": False, "error": str(e)}, ensure_ascii=False)
    except Exception as e:  # nepredviđena greška ne smije srušiti aplikaciju
        return json.dumps({"ok": False, "error": f"Neočekivana greška: {e}"}, ensure_ascii=False)


def configure(preset, api_key="", model=""):
    return _run(lambda: _service.configure(preset, api_key, model))


def generate(kind, text, subject, count=5):
    return _run(lambda: _service.generate(kind, text, subject, int(count)))


def chat(message, context=""):
    return _run(lambda: _service.chat(message, context))
