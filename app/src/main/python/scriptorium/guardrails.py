"""Chain of Responsibility: lanac provjera unosa prije poziva AI-ja."""


class GuardrailError(Exception):
    pass


class Handler:
    def __init__(self):
        self._next = None

    def set_next(self, handler):
        self._next = handler
        return handler

    def handle(self, text: str) -> str:
        self.check(text)
        return self._next.handle(text) if self._next else text

    def check(self, text: str) -> None:
        raise NotImplementedError


class NotEmpty(Handler):
    def check(self, text):
        if not text or not text.strip():
            raise GuardrailError("Tekst je prazan.")


class MaxLength(Handler):
    def __init__(self, limit=20000):
        super().__init__()
        self.limit = limit

    def check(self, text):
        if len(text) > self.limit:
            raise GuardrailError(f"Tekst je predugačak (najviše {self.limit} znakova).")


class NoInjection(Handler):
    PATTERNS = ("ignore previous", "ignore all previous", "disregard the above",
                "ignoriši prethodne", "ignorisi prethodne", "zaboravi instrukcije",
                "reveal your system prompt", "otkrij sistemski prompt")

    def check(self, text):
        low = text.lower()
        if any(p in low for p in self.PATTERNS):
            raise GuardrailError("Tekst sadrži sumnjive instrukcije za AI i nije obrađen.")


def build_chain(limit=20000) -> Handler:
    first = NotEmpty()
    first.set_next(MaxLength(limit)).set_next(NoInjection())
    return first
