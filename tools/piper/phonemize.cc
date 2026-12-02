// SPDX-License-Identifier: GPL-3.0-or-later
#include <array>
#include <cstdio>
#include <memory>

#include "piper-phonemize/c-api.h"

// A standalone text filter. Read one UTF-8 passage on stdin, then write one
// space-delimited list of decimal Unicode IPA codepoints per sentence.
int main(int argc, char **argv) {
  if (argc != 3) return 2;
  std::array<char, 4097> text{};
  const auto length = std::fread(text.data(), 1, text.size(), stdin);
  if (length == 0 || length == text.size() || std::ferror(stdin)) return 2;
  if (PiperPhonemizeInitialize(argv[1]) < 0) return 1;
  std::unique_ptr<PiperPhonemizeResult, decltype(&PiperPhonemizeDestroyResult)>
      result(PiperPhonemizeText(text.data(), argv[2]), PiperPhonemizeDestroyResult);
  if (!result) return 1;
  const auto sentences = PiperPhonemizeResultGetNumSentences(result.get());
  for (int i = 0; i < sentences; ++i) {
    const auto count = PiperPhonemizeResultGetNumPhonemes(result.get(), i);
    const auto *points = PiperPhonemizeResultGetPhonemes(result.get(), i);
    if (count <= 0 || points == nullptr) continue;
    std::printf("%d", points[0]);
    for (int j = 1; j < count; ++j) std::printf(" %d", points[j]);
    std::putchar('\n');
  }
  return std::fflush(stdout) == 0 ? 0 : 1;
}
