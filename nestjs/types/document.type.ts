export type DocumentSnapshot = Readonly<{ id: string; title: string }>;

export interface ReplicaDocuments {
  findDocumentById(input: { id: string }): Promise<DocumentSnapshot | null>;
}
