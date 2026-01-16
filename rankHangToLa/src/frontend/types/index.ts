export interface Image {
  id?: number;
  fileName: string;
  filePath: string;
  fileUrl: string;
  projectId: number;
  rankLevel: number | null;
  position: number | null;
  rowPosition: number | null;
  isInRank: boolean;
}

export interface RankProject {
  id?: number;
  name: string;
  description?: string;
  createTime?: string;
  updateTime?: string;
}

export interface RankLevel {
  id: number;
  name: string;
  color: string;
  textColor: string;
}

export const RANK_LEVELS: RankLevel[] = [
  { id: 1, name: '夯', color: '#FF0000', textColor: '#FFFFFF' },
  { id: 2, name: '顶级', color: '#FFA500', textColor: '#000000' },
  { id: 3, name: '人上人', color: '#FFFF00', textColor: '#000000' },
  { id: 4, name: 'NPC', color: '#F5DEB3', textColor: '#000000' },
  { id: 5, name: '拉', color: '#FFFFFF', textColor: '#000000' }
];