import {Beneficio} from './beneficio.mode';

export interface Transferencia {
  id?: number;
  dataHora?: string;
  valor: number;
  origem: Beneficio;
  destino: Beneficio;
}
