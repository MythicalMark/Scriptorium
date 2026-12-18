"""AI provajderi. Adapter: svaki provajder ima isti interfejs complete(system, user).
Factory: ProviderFactory.create(...) pravi provajdera po nazivu."""
import json
import re
import urllib.error
import urllib.request
from abc import ABC, abstractmethod


class LLMError(Exception):
    """Greška pri komunikaciji sa AI servisom ili neispravan odgovor."""


class LLMProvider(ABC):
    name = "base"

    @abstractmethod
    def complete(self, system: str, user: str) -> str:
        ...


# ---------- pomoćne funkcije za probni (Mock) režim ----------
def _payload(user: str) -> str:
    m = re.search(r"<<<(.*?)>>>", user, re.S)
    return (m.group(1) if m else user).strip()


def _sentences(text: str):
    parts = [s.strip() for s in re.split(r"(?<=[.!?])\s+|\n+", text)]
    out = [s for s in parts if len(s) >= 20]
    return out or ([text[:200]] if text.strip() else [])


def _terms(text: str):
    words = (w.strip(",.;:()\"'") for w in text.split() if len(w) >= 7)
    return list(dict.fromkeys(w.capitalize() for w in words))


class MockProvider(LLMProvider):
    """Radi bez interneta i bez ključa: pravi strukturu iz samog teksta."""
    name = "mock"

    def complete(self, system: str, user: str) -> str:
        if "TASK:chat" in system:
            return ("Ovo je probni odgovor (Mock režim). "
                    "Unesi API ključ u Settings da dobiješ pravi odgovor AI-ja.")
        text = _payload(user)
        sents, terms = _sentences(text), _terms(text)
        if "TASK:script" in system:
            return json.dumps({
                "title": sents[0][:48] if sents else "Nova skripta",
                "summary": " ".join(sents[:2]),
                "sections": [{"heading": f"Tačka {i + 1}", "text": s}
                             for i, s in enumerate(sents[:5])],
                "key_terms": terms[:6],
            }, ensure_ascii=False)
        if "TASK:quiz" in system:
            wrong = ["Ovo se ne pominje u materijalu.",
                     "Suprotno je navedeno u izvoru.",
                     "Tvrdnja bez veze sa temom."]
            qs = []
            for i, s in enumerate(sents[:3]):
                opts, pos = wrong[:], i % 4
                opts.insert(pos, s[:120])
                qs.append({"text": "Koja tvrdnja potiče iz tvog materijala?",
                           "options": opts, "correct": pos,
                           "explanation": "Tačna je tvrdnja koja se nalazi u tekstu."})
            return json.dumps({"questions": qs}, ensure_ascii=False)
        if "TASK:cards" in system:
            cards = []
            for i, s in enumerate(sents[:5]):
                term = terms[i] if i < len(terms) else f"pojam {i + 1}"
                cards.append({"front": f"Šta znaš o pojmu: {term}?", "back": s})
            return json.dumps({"cards": cards}, ensure_ascii=False)
        raise LLMError("Nepoznat zadatak.")


class OpenAICompatProvider(LLMProvider):
    """Radi sa svim servisima koji koriste OpenAI-kompatibilan format
    (Gemini, Groq, OpenRouter)."""

    def __init__(self, name, base_url, api_key, model, timeout=60):
        self.name, self.base_url = name, base_url.rstrip("/")
        self.api_key, self.model, self.timeout = api_key, model, timeout

    def complete(self, system: str, user: str) -> str:
        body = json.dumps({
            "model": self.model,
            "messages": [{"role": "system", "content": system},
                         {"role": "user", "content": user}],
            "temperature": 0.4,
        }).encode("utf-8")
        req = urllib.request.Request(
            f"{self.base_url}/chat/completions", data=body, method="POST",
            headers={"Content-Type": "application/json",
                     "Authorization": f"Bearer {self.api_key}"})
        try:
            with urllib.request.urlopen(req, timeout=self.timeout) as r:
                data = json.loads(r.read().decode("utf-8"))
            return data["choices"][0]["message"]["content"]
        except urllib.error.HTTPError as e:
            if e.code == 429:
                raise LLMError("Dostignut je limit besplatnog API-ja. Pokušaj kasnije.")
            if e.code in (401, 403):
                raise LLMError("API ključ nije ispravan.")
            raise LLMError(f"Greška servisa (HTTP {e.code}).")
        except (urllib.error.URLError, TimeoutError):
            raise LLMError("Nema veze sa internetom ili servis ne odgovara.")
        except (KeyError, IndexError, ValueError):
            raise LLMError("Neočekivan odgovor servisa.")


class FallbackProvider(LLMProvider):
    """Pokušava provajdere redom dok jedan ne uspije."""

    def __init__(self, providers):
        self.providers = providers
        self.name = "fallback"

    def complete(self, system, user):
        last = LLMError("Nema provajdera.")
        for p in self.providers:
            try:
                return p.complete(system, user)
            except LLMError as e:
                last = e
        raise last


PRESETS = {  # provjeri aktuelne nazive modela u dokumentaciji servisa
    "gemini": ("https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.5-flash"),
    "groq": ("https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    "openrouter": ("https://openrouter.ai/api/v1", "openrouter/free"),
}


class ProviderFactory:
    @staticmethod
    def create(preset: str, api_key: str = "", model: str = "") -> LLMProvider:
        if preset == "mock" or not api_key:
            return MockProvider()
        if preset not in PRESETS:
            raise LLMError(f"Nepoznat provajder: {preset}")
        url, default_model = PRESETS[preset]
        return OpenAICompatProvider(preset, url, api_key, model or default_model)
