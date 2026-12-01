import { api } from "./api";

export const tagService = {
  /**
   * Busca tags cadastradas na tabela 'tag' do banco de dados (todas ou filtradas por termo).
   * Chama GET /tags?q=...
   */
  async buscarTags(query?: string): Promise<string[]> {
    try {
      const trimmed = query?.trim();
      const { data } = await api.get<string[]>("/tags", {
        params: trimmed ? { q: trimmed } : undefined,
      });
      return data || [];
    } catch (error) {
      console.warn("tagService.buscarTags: backend indisponível. Usando tags locais.", error);
      return [];
    }
  },
};
