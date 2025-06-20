import {
  Component,
  ComponentRef,
  CUSTOM_ELEMENTS_SCHEMA,
  inject,
  OnDestroy,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TripService } from '../../../services/trip.service';
import { TripDto } from '../../../dtos/TripDto';
import { TripUpdateComponent } from '../trip-update/trip-update.component';
import { NgForOf, NgIf, NgStyle } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { LocationService } from '../../../services/location.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { NoteViewComponent } from './notes/note-view/note-view.component';
import { NoteDto } from '../../../dtos/NoteDto';
import { NotePreviewComponent } from './notes/note-preview/note-preview.component';
import { CountryComponent } from './locations/country/country.component';
import { LocationDto } from '../../../dtos/LocationDto';
import { MatIcon } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { DocumentsDialogComponent } from '../documents-dialog/documents-dialog.component';
import { DocumentsService } from '../../../services/documents.service';
import { DeleteConfirmationModalComponent } from '../../delete-confirmation-modal/delete-confirmation-modal.component';
import { MapsComponent } from './maps/maps.component';
import { HttpErrorHandler } from '../../../shared/http-error-handler.service';
import { UserManagementComponent } from '../invite/user-management/user-management.component';
import { TripNotificationService } from '../../../services/trip-notification.service';
import { Subscription } from 'rxjs';
import {
  TripNotification,
  TripNotificationTarget,
  TripNotificationType,
} from '../../../dtos/TripNotification';
import { LocationType } from '../../../dtos/LocationType';
import { LocationVisibilityDto } from '../../../dtos/LocationVisibilityDto';
import { DateFormat } from '../../../shared/format-date';
import { TransportationService } from '../../../services/transportation.service';

@Component({
  selector: 'app-trip-details',
  imports: [
    NgIf,
    TripUpdateComponent,
    NgStyle,
    CountryComponent,
    MatIcon,
    NotePreviewComponent,
    MapsComponent,
    NgForOf,
  ],
  templateUrl: './trip-details.component.html',
  standalone: true,
  styleUrl: './trip-details.component.scss',
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class TripDetailsComponent implements OnInit, OnDestroy {
  @ViewChild('modalContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  @ViewChild('mapsComponent') map!: MapsComponent;
  modalRef: ComponentRef<TripUpdateComponent> | null = null;
  isModalOpen = false;
  placeLocations = [];
  allTransportations: any[] = [];
  subscription?: Subscription;
  polylineString =
    'msfeH{o|bBt@^fB|@\\X^TNHBD@@HF|AbAGN]lAGLHJ`Az@HHBDx@v@@@DBJ@|@dA`@f@\\[f@Y`@Qt@_@HEHAx@XPLHe@D[@WAQJe@?C^qC@E@E@G@GBE?A@A@A@AJw@L_APsA@E@M^gCf@kDJy@Do@dBy@b@SdAg@DAJGXOBLDBBB@@B?F@D?LERMhAg@~@e@LGz@]t@_@nB_ALOFKBELe@Nw@Hc@?CBG@G@C@CFMDGBGJMHMf@k@h@w@PUJOP[P]DKBGBIBKb@_BZoA^uAl@{BDSPm@DSLe@Ng@?ADO@CDMPe@Na@DKJMVq@Pg@HUJWp@eBnB}Fh@gBNi@h@gBFUFSNe@Le@DKLi@?CBIT{@Ja@H]D_@DWBUBW@S@U@O@QD]DWF[T_BJq@DWF]p@oEF[RqADYDe@l@Vp@XTLF@DA@?BADGj@m@\\_@PO@ADEZW@AZU@A^U`Ai@VIXI\\KVG^IBA`@E@?^AJ?\\AV@D?T@D?B@H@H?b@HRDl@N^NLDB@HBLF@@\\Rj@\\VP@?D@B@B@B@D@L@B@RDRBF_BDe@BUBYJmABOPgAHi@Le@Rw@J]Xu@BSBQ@EBIBIBKBGHS@CHQ@CDIFOLWHOLUZk@b@s@@APWFIV]JQDGNUJMJMZWRQ^Y@A~AqAf@_@BABCDEBAFIFEHIHKBCp@_AV]TYBCHKHMHIJMDEFGHIHGFGTQVOXKv@i@tA{@|@e@HEz@i@d@YPKPEFAJGLIXO^QDEh@YRIPIb@OXGJAJEJCNEPAPAF?F?H?H@H?J@F@H@ZHVD`@Ft@LTDhARfARL?r@FbBRl@JH@LBL@JBT@RB^GvBZxBZD?PBL@v@Jv@JVDRBNBPBH@D@d@Fd@HB@D?b@DH@PBh@HF@F@FBJBZHLBVJRHHBJFDBRJPLRNPNPPDBJNNPBFNRP^P\\BFP`@FNHV?Bh@hCBZD^Fj@?D@JFl@@DFj@JhAHhAFr@Fb@?B@HDX@P@JFZBNBVF^b@nBFRHVDLN^BJFJLXJTLVLPXd@TRZ`@DD`@l@r@~@t@fAJNTXLPZb@V\\T\\vCbEtBvCRVFFPVLPRXPRZ`@rA`B^Xb@\\NJTPLF@@VNJD\\PPFJDD@JBTHHBHBj@LXFNBD@B@F@h@Jf@Jl@NPDHB@@NFND@@FBPHJF^RB@NLRLNLXXTVV\\VXZd@Zf@LTLTVj@LVHTTp@Rp@H\\Np@@DDTPjAd@zD@JBLFj@\\zBZ~AT~@Rv@X`AL\\HRJV@DTh@@BJVFLFJTd@Tb@LTJNJNV`@f@n@h@n@PRZZTRPPTPLJ\\VJFLHTNf@VPHPFTLB@XJ\\LD@RDD@\\H@?\\F^F@?ZD^Df@Bh@?rB@L?L?\\A\\Ah@Cb@?J?N@R@l@@n@Fd@Jv@Tj@Tb@^f@\\VXX\\NRFHJRNVHNLVJTHTPd@Ld@FXHZDTHf@DXBTBTBXBj@BV@\\?d@@n@At@ANAZCv@C\\C\\C^?BCTKlAMlAQzAUtBI|@UvB[tCUnBOzAm@|F]~CK`AO`BO|A?DI`AI`AAJGbAKpACd@I`AEn@GpAGnAKvBGjBElAClA?LAd@Ad@AfAATAhACjB?x@AL?zB?|B@nA@dA?D@dABx@?V@Z@ZDfAD`A?@HjAHhADd@Bb@LlAHn@FZTvAFVXlAXjAPv@DL@B@BDPHRDJBJL`@L\\FPHRDLLXHVJV@B|@nBHRJRd@|@FJJR@@Zj@P\\^l@JPBBjAjBPXBDDDBDPTDFv@hA^h@^h@TZFHDFnAfBBBh@v@DFDHPVj@x@z@lAb@n@v@hAf@t@zA|BV\\FHHNdCrDpBvCZd@LN^h@PVV\\@@n@x@X\\NPRTp@p@HH@@FFt@n@f@^z@h@VNTLLDJFlAh@|@^JFFDLJ~@ZvBp@x@XzC`A?@~MlEv@VjDjAF@ZJFBtAb@hJ|CpSzG^LTH\\L^LFBv@T\\J`A\\LDJBB@XJb@N\\J^L`AZ~@ZB@x@V~@ZZJz@XD@`A\\XHb@Nx@VdBl@HBRHHBjBl@RH^JVHh@PZJXHFB?@@?XHRFLDNFZJb@LRHTFHDpH~Bb@Pd@N^J\\L^Ld@NtBr@xC`AdBj@nExAjEvAZJb@LrBp@n@TTF~@Xh@PZJt@Rv@TFBl@Pn@PXFd@Lb@J\\HB@v@Pp@N`@Hl@L`@Fb@HxBZXDJ@l@HtCX`BHvAHnADl@@d@@b@@l@?nA@r@AdACh@At@AlBI\\CB?|@G|@ITCdBQf@G^E^G^E`@GZGb@I^Gb@I\\G|@S~A_@RGLANEf@MrA_@dBi@j@S^OjAc@hAe@v@]t@[ZQ\\Ob@UzAu@r@a@d@Y|A}@DAjCiBZUJGx@k@|DsCtCqBROROXQl@c@JGj@]dCeB@AzFcEt@k@lBuA@?bBiANKJGBCl@c@vAeAlDcCbKkHPMf@]l@c@t@g@`Ao@b@Y\\Ud@Wl@a@n@a@LInBiAnCwAxAy@LENGf@YfCmAJG|Aq@~@a@dAa@FCLGDCx@YVI`A_@JCRG\\MZKhBm@dEiAj@OpD}@fEw@rCg@RC|AKh@Ir@MfD]jFk@pAMjQcBxJ_A@Al@GlEa@jAM|@GhBUhHo@RCbAKn@ELCRAJAb@ED?z@Ib@Eh@Gz@IPC`@Ch@GTAHATC^E^E`@E^E^CpBQXE^E\\ExAKd@Ex@IpD[B?rD]`DWfFe@bAIbEYzGYd@Cf@AxCGrACb@?f@Av@?fA?^?B?jB@R?j@@j@@h@@bEL|@D~AHb@Bh@DF?h@Dt@HlALP?L@JBVBd@Dj@FV@D@@?b@DdAJf@Dd@HtAT|ATbAPpATLB|A\\|A\\TFhAX^H`AVVFtA^bAXh@NrA`@F@dBj@PFdBl@BBhA`@t@VnAf@ZL^N^Pt@ZJDn@Xn@XB@rAn@hAh@tAp@z@b@VL`Ah@r@^nBjAtCfBXPDD|AbALH~@l@hD`C`@XhAz@`Av@h@b@`ClBPN`Az@t@n@ZXz@t@t@t@t@r@h@f@bA`ANNDDhBhBdAhA`@d@RT`@d@V\\fAnAr@x@hC~CPP@@Z^pA`BfE~FdFzH~CbFjClEjAtBTb@v@tAXd@zH|MvBzDzB`E|FhKtIvO|BzDz@~ABBd@x@`@t@PX\\p@fCrEhApBJPtHbNHN`BtClBhDfB|C`AbBd@x@Xf@HNnBnDXf@nGbL~CxFT^PZDH`F`JpIfO|JrQvAdCn@hA~ApCn@hAbBzCPZVb@~ArChAjBz@zAvApCrBrD`@r@fFzJHNFJDH~BpE~@jB~B|EjC`G`BzD?@f@nAd@lA\\x@h@xAd@nAVr@b@nA`@nAb@pAPh@`@pAn@pBLb@xBnHlAnERr@Nl@tAjF@BzBbJjGpXhLze@jFtShBrGhA|D`@tARn@Tz@@BFVHVd@~Ap@vBb@tAFRDNLXHX`AvCrAvDpBnFt@nBfClGz@nBLTRd@j@lA@@HP~GpNTf@lA|BbD~FvA`CzAfCx@pAj@z@DJJL`AzAjD|EpBlCT\\VZrG|H`ExE\\^PPLJ~AdBtB|BRTRRDBBBFFDDJJLLFFFFhJjInC`CHDVPj@`@d@\\LHrAbAv@j@ZXLHJJ~AhANLNJ@?fChBBBjBpALJ^V@@JH@?FDFDZV\\TRNrGbELHD@DDJDBBB@zA~@z@d@hAn@hBbAjDjBDBJFNH@?FBDDxBfApCrANF`F|Bp@Xl@T\\LVLf@RrAh@t@Xr@ZdBn@fC`Az@\\pBp@fCx@~Bt@nEtANDlCr@p@Px@Rx@RbBb@JBRD~@TZH^Hn@NlAV`ARxFfAbB`@dEr@VDtARVBn@HB@~ATl@FPBpAPNBlHt@pGj@j@DZBR@R@f@DXBvAJdBJfAFbBHhBJR@jAFnBH`EN\\@\\@N@F?f@Df@@n@BtFNr@@p@Bv@Bn@@v@Bt@@hIPzGNt@@z@B|@B~BF^@dDF`@@b@@N?hJTl@@|DHjLR`@@h@@`ABV@r@@`@@R@N?T@|@@F?f@DF?l@Dv`@`AT?^@lIRr@Bp@@nXd@jBFpBFxFVxF^~F`@`DTvBVdCZb@HjBXxCh@`Cj@fCl@jA\\NDPDb@N`Bf@zBv@lBt@hBr@lErBv@^|ElC|@j@zA~@~AdA~@n@bAp@vB~ApA`ApAdAj@d@|@v@n@h@xAnAhB`BrAjAjC`Cl@j@`B`BrAnAhAjALL\\\\zFxFlDjDn@n@t@t@x@t@vCnClE~DhAdAh@f@nBdBfBxAb@^@Bd@^DDdAz@~@t@h@`@bBfAx@j@hBnAp@^f@^TN~@j@n@`@h@XfAl@RLv@b@v@^XNNHTLpAl@tAp@n@Zz@`@f@TLDVLLDB@NFz@^dBp@vCdAvJxCr@NNDNBj@Nz@RNFfA\\lBd@n@LJ@v@LB?dC`@lC^lAPdALdCV~@HpAHD@H@L@B?F?nAHpCLrCF`BDnBBpA?~CBdB@vCCb@Ab@?@?x@CtCAjAAhACzBOzAIHA~@IlAEvAMD?B?nAMrAMh@Er@Gd@EbFm@^G`@ExDi@tEw@bB[~A[PEl@MrA[pBi@`Be@p@SZOdAU|Ag@|Ai@bA_@rCeAj@YNGjD{AxBeA~Aw@lCwAtFcDLI^U`@UjAu@`F_DpFoDfCcBdBkA`DwBpDcCbDwBzBsAnA{@|AgA`Aq@fBkAbDuBn@_@|@k@XQx@g@h@[~@i@ZSnAu@j@WzCaBtC{A`Ai@LG^StBcA@Ad@UVMf@Up@[NIXMXMVKb@S`@OTIrDwA~@c@`@OXM|@]j@SbAa@FC\\M`@MXKLEXKz@Y`@OFATIZIx@WVGRERGRGd@O^KHCNErAc@`@KnA_@NCNEj@QpA_@p@SnBg@`Ba@~@UhBa@fDo@`Cc@bAO~Fw@vBU|BKh@G`@EXC\\CVCbAKxCUVAj@CfCQ@?bAGTAVAf@Cb@AHAJ?\\CxAEh@Cr@Cr@EZ?\\AJ?JAR?TAVAZAB?Z?N?NAp@AV?vAAx@Az@?TAz@?\\?fBClBAnAAN?JAjECXAlCAbDCLAbA?xCCnCCp@AL?VAhAAb@?TAl@?tOInCALA@?`BCX?VAdB?rA@dB@|A@zABB?X@f@BH?vAH~AHrAJfAJ|ANz@JdAN~@L@@~@NfBZnB`@nBb@jBd@`AX|@VrA`@\\J~Bv@xBx@vB~@xB~@jCpArBhAvCdB`CxApAx@`@\\`@XZNRPdBpAbBvALH?@zAlAzArAvBtBzA|AzB`CxBjCl@t@fApAFJj@r@\\f@X\\vDpFp@`AZd@zAjC@DRXDHV`@DHNXNTBDXf@@@R^T`@?@^p@JPLVVd@DFTb@j@dAr@vAlAhCx@bB|@rB~AnD~KjWfGlNjF|LfB`EhAlCtB|Ej@nAxK`WpCpGnAtCxGlObFlL|F|Mt@dBTf@`A|BLTvCzGxBhF`BtD^|@Vn@j@nA`@|@`@z@Th@jBdEhAjCd@dAb@`ALXJP@DBFDFDJBHFL`@x@lC|FlAdCpAjCbArBfAzBjA~B@BnAfCjAdChAzBJRh@dAp@xAFLLTJRHLFLDNLRfAdBhDrGb@z@`EzHR^LTJT@BfBrCJPJNFJFJHNJN`@p@x@rANT~KzNbFxEx@h@h@d@v@h@dAt@jAr@pAv@@@tAv@`Al@`Bv@v@^t@Zb@RNF\\Jh@Ph@NjDx@z@L@@bAPRDXFt@Ll@HXDXDP@ZBt@Fj@DtADbABnB@pAAnDWdBMNA`CSxBU`@EzAOdFg@TAt@Cz@If@Eh@ItAQlBQhAIdAG~@Gj@CR?l@Cx@At@Ct@?jA@\\?\\@@?H?`@@n@Bp@BnAJl@DP@r@F^D\\D\\D\\D@?`@FVDJBj@Hb@H^Ht@LzA\\b@Lz@Tv@Td@Nv@Vz@Xz@Zv@Xz@\\hBt@vAn@x@^x@`@x@b@rE`CnCxAdB`AtBlA~Ax@dAb@tAr@z@`@r@Zv@\\`A^VJFB^LJB`AZp@RVFlBd@TDfCb@F@^Db@Bb@@V?^B^@T?F?^@^?^A^A\\Ab@A\\Ch@Ev@I`BUn@MdAU^K`Bg@|@]hBq@`@O^Of@QrB{@z@a@~@_@dBs@`Bm@bBi@p@Sn@QfAWnAUfAQpAQz@IhAGz@EhACnB?vABdABp@DpBJzBLzE\\pBPfDZnCXr@Jr@HnM`BnANnLzAr@Jr@JrEl@`@FZD^DRBr@JXDH@N@t@JRBr@J~@LD?ZDj@HJ@`@Fv@JjAN`@DlCXTBD@ZBzE`@RB~AFvBLV?hBB@?b@?Z@jAArACxBGLAn@EbBO~ASzAS^KpB]pD_ArBm@f@Qf@Q~DsA|@[x@[n@ShBm@bBi@bA]zBq@bCs@bAYz@WXIj@On@Qh@MLEJCDAHCJCZINEDA@?TIjA[n@ObB_@LCrAa@FABADAFALE^Kr@SzAa@zDkAtBw@`@Mh@QXK|@]x@]rD{AxAq@|As@vBgAzAu@fBcAPKRKfAi@fAg@dAm@r@]f@Yp@_@FCTM\\O\\Ql@SNE^MXGd@KbAMz@GfAC`ABzAN~AZzBv@@@`@P`@PXLl@VNFz@`@|@\\B@n@VFDr@Xh@R`Bj@^N~Ah@ZL`AZlBl@F@JDbAXZHTF`AVz@RXHVFB@j@LPFr@NNDb@HpB^b@H|AXv@Nv@LRDp@Lv@JpAPnALj@FD@RBTBR@L@f@D`AB\\?b@A`@A^CLCHAF?`@GXGb@K^I\\MZKb@QZO`@Qf@WPI^Qv@a@^QZK`@M^K\\G\\ELAn@Gd@?V?d@@`@@ZDf@FXFXFh@Rn@Vh@Xf@\\l@d@VVVZf@n@`@n@b@x@Xl@FJ`@`APf@Rh@HPZx@Rf@Pd@Vh@P`@Xj@RZV`@Z^BBj@n@n@j@l@b@h@\\f@VbBj@rATx@HjCPX@^B`@Bt@Dh@B^Bb@B@?~@FnAHb@B`@BF?XBf@D^D\\FTDB@F@^H\\Jp@Xf@TRJp@d@l@h@d@d@t@v@t@hAb@z@N\\Tf@`@`A\\~@p@jBVn@HT`@nAb@lAf@tAHRDJj@`B\\dAN`@BFXt@J`@Pf@VhALp@@L@DBNHb@BVJp@JxAHvADx@JlBBn@Fx@?HFl@BVD^XlBTfAFVJb@b@xAj@xAt@|Ap@dAPT^d@f@h@l@f@ZTXR|@b@b@Pv@Rf@Jv@Jh@Bt@?n@Al@EDA\\EZENEBALCLCLEHCPGLETKXM\\OFCz@_@x@a@`@O^M\\K`@I\\G^G`AK~@I\\CbAM|@O|@W^M^OFC^SFEJE\\S\\Ul@g@HG@AHKb@_@r@u@t@y@X]t@s@Z[^[FGPM^WZQZO`@O|@W^I^G^E\\CTAL?^?|@D\\Bb@Fl@L\\Ft@Ph@JtARZB\\B`@?b@?`@A`@EZE^I^IZIJEHCJE^Mf@U\\STMv@m@bByAjAeAVSPMj@c@h@YNI@?DCFC\\K`@M^ITEJAXE\\E`@A^A`A?F?X@|BPd@@\\@X?z@AZCPAZE`@IXGb@Mx@]^Qt@e@`@Y^[XWr@y@TYXa@V]`@w@JQd@iAPg@Rg@|@_DRq@Ng@Ng@Pe@BIN_@BILYFOLWRa@Va@V]T[?ATWDEX]ZYrAkAdA{@f@a@d@c@dAeAt@{@p@y@RYDGl@}@h@{@\\m@f@_Al@qAPc@Pa@f@uA^gAPm@`A}Cb@uAn@{Ap@oAb@s@NUf@k@j@o@n@e@XSTOJGl@[RId@Qr@Q`@K\\E^Cp@En@@j@@|BTZD@?r@Ff@B`@?\\?b@A`@C\\G^G^I^M\\M\\Mx@e@z@i@\\YXWXUb@i@~@eAX_@^a@X[ZY\\[XU^WXQZQ^O^O^I\\I^G^E`@C\\A`@A^@L?T@l@HnATZL\\J`@PZPXP^TXV\\XXXXZZ^V^T\\V`@Td@Rb@Rd@Pf@Pf@Pl@Lh@Lj@Jj@Jh@Jl@Hr@Dd@Dr@Bj@Bh@@^@bA?f@?z@Cf@Ah@GdAEb@En@Gn@Il@Ij@]fCG^CN?@Il@Ed@ADEl@Gn@Er@Cj@?DCp@?n@Al@?p@@l@?`@Bp@Bl@Dp@Dj@Fl@Hl@Fl@F\\BL?@Jj@Nt@\\xAPj@Ph@@BL^Pf@Rd@P`@Td@f@hARb@P^P`@Rn@FRDJ\\hAR|@VfA@B?@@HH`@RfALp@Ln@BJ?BNl@XfAVv@Pd@d@fAZn@LTR\\NRHLBBHHNT@@RVDFDBh@j@rAbAj@ZPHv@V\\Ll@T~AJzADrBQbNmD\\AZ?XAV@J?J?F@F?DAD@@AP@L?RAL?P?NAR?^C`@E\\Gf@ITG^Mn@WVMHEZQ~@e@x@a@dAg@|@_@v@[TIXGVCVCVCTA\\A`@@Z@b@B^DZFTD\\Jd@N^Nd@VZP\\T\\V\\ZXVVXRVDD@B@??@BD@@pBjCr@dA^h@`@h@n@~@T\\^f@LTLPJPpBjDrAhCFLj@lAfB|D@B@DbA~Bb@dADHfEtJr@dBTh@|@pBTb@Zh@LVTZLNLPLLFHXX\\XPNZTNJDB\\Rd@Vv@XLDHDRD`@H`@FTBX@V@X?b@Av@CVE\\EXGVI^K\\M^MVKf@UTOd@WjAy@ZUdCiBvGyE`As@TSpDkCvAgA~@y@DELONOVWZa@j@w@v@kAj@eAl@mAVk@h@yATo@`@oAd@kBh@cCZyALm@VcAJc@FUJYDONc@N_@\\_Ab@y@P[^o@PW^g@NQ^a@b@c@XW^WFEZUr@a@r@[FEBAd@Ql@SXGVGb@Ih@Gj@CRAZA`@@X@b@Bj@H~@P`@J\\Ld@PZNXNp@`@`Ap@VTZXDDj@l@^h@h@v@b@v@d@~@Pb@Zt@ZbARp@T~@TdAJl@Lz@NvAJtAFnARdFDt@FhADh@D^D`@Fd@F`@DVBNJh@Ld@Lh@J\\Lb@Tj@Rf@Xr@\\p@b@t@FJ^h@`@j@|@nAt@`A`@h@b@j@^f@f@r@\\d@t@fAz@nAd@n@`@j@RVb@d@VTf@b@NJVR^Pp@XBBl@PZFTFB?LB~@Jd@Db@@tAEdAMB?v@Q^O`@Ot@]d@YtA}@rA}@`@Wv@_@`@Qd@Qx@SVEVEJA\\El@Cn@?t@@l@BVDNBp@LRFVFr@V^Pb@T\\RTNXRJHPPTTf@h@r@|@j@x@NVDHDF\\n@Vn@Rf@DJp@~ADLZt@JPFPNZT`@NVFHPZTXFHV\\TVXV\\ZLJd@\\VPt@`@j@Tf@NXH^F\\Fd@D`@@L@N?X?PAPAPAZC^Gn@Mz@Wz@[\\Qz@e@XUZS^_@l@o@FIzAgBv@}@PS\\]@An@k@jAw@d@[VMXMXM`@Mf@QpAYt@Mp@KhAMxAQjAMv@Kn@IjAKzAMxAOlAK|AQZA\\ETATAb@ApA@x@F|@Lp@LjA\\bAXjAZ`APRBXD\\DXBj@Dt@@Z@b@?`A?\\A|@CbBGbBCbBGzAGd@C^A\\CZA|@Gd@C`@C\\E\\CdBQv@Mb@GjC]t@SVG@?`E}@|@U~@Sz@Od@G`@C^Az@@\\B^Bd@H^H`@J\\L\\L\\Px@`@XN`@RXNXNXLh@N^Jb@H`@F^B`@B\\@\\?b@C^CXEDA\\G@A`@KZIz@[b@S^QZO\\OFCn@Wd@Q^M\\KZIb@K^I\\Gz@Op@IPE~@Mz@Oz@Od@Gx@Of@Gx@Mb@Gb@E^C^A^?`@@T@D?\\Dd@FZH^H^J\\L\\NXNd@Vr@`@|A`Ax@b@\\N^N\\L\\H\\H`@F`@D^DX@f@@^AZA\\Ab@Gz@Ob@MTGh@Uh@WVORMBAx@k@pBoAlAs@DC`Am@tAw@vBqArCeBZSTM^SXO^Od@S`@Mr@O`@Id@E`@Ct@A`@@^@ZDXBr@Ln@TB@NFLFf@Tv@d@^Vl@h@b@b@j@p@\\d@n@~@j@x@FHj@v@l@r@z@~@l@h@\\Td@\\p@`@f@V^NRH\\J`@LF@t@PF@TDj@F\\DT@`ADh@?~BCv@Af@@`@@^BZBZDb@FZH\\L^L\\NZP^TZTZTZXPPHFBBNPFDDFPTV\\Xb@Zh@f@x@Xl@Vh@L\\Tj@Xz@b@pAd@nAb@hAVp@Pf@Rf@Rh@Ph@Tp@Nh@VbAf@rB\\~AXjANh@FPLb@^bA~@tBRZ@BPX\\b@TVf@f@BBJJf@d@nBxAlB`BTXZb@nApBDJBDJVBFDFTf@d@rARp@ZhARn@J`@f@zA`@hAFJ`@z@f@~@V\\DHRXX\\Z^ZXXVHFRP\\Pv@b@^Np@V~@Rj@Jz@HnHPvBDv@@~@A`@?dBE^EZAXEf@G`@GHCVEf@Mv@UZMx@[zCoA`A_@v@]j@Sp@SrA_@dAW`AS|@Of@I~@KzBSnBElAAF?b@?v@@zABv@BzCLvCN|CNbBFzB@nCER@R?LAHATAp@AJAdAKHAb@G@?jAO`BYn@OnA[rBo@`A]l@W^O|Aw@rAu@HErA}@~AmA~AqArAiArAiAlBaBnB}ArB}A~AiAf@]`@UpCcBbBaArBeArAq@\\MhAc@h@U@?dBm@r@UbBi@zAa@BAzCs@d@IxAW`@G|Be@DAlCWfAKpDMRA|CEJAB?tABlABV?Z@X@dBF\\B|@F\\BF@ZBb@D`@Dl@Hb@B`@DNBJ@PBZDVDJ@RDH@VFh@J^J\\HVFfBb@TF|@Tj@PvAd@b@Lx@XbA^`@PJDTJ`@Pz@^|BbAvAt@XNVNVNpElCvBrAB@FDNJrDvBNJB?\\R@@\\R@@`@TD@VP^R`@TXNDDx@d@FDt@`@l@Z`Af@TLj@Z`@R`Ah@^R?@FBXPFBVN`@T^T@@jAp@tAx@~@j@hDxBv@h@FD@?DDd@ZrB~AlAdAx@x@`@b@hBlB~BrCt@z@~CtDdArA|AnBjB~Bp@v@VZpBdC@?@@JLBDf@h@xCbD|A|A~A|An@n@HHv@r@nD~C\\XNNrAjAf@b@tBbBjCvBz@n@|@p@`CfBxA`ArA|@nAx@@?~@j@`Al@~Az@bFlCdAh@n@Zj@Vx@^vAn@xAl@tBx@d@PpAd@NFFB`A\\p@VdA\\~@XlBj@dAZfEfAnBb@t@P~Bd@fCf@fARvCd@|ARdALF@nANL@D@R@r@H|@J~ANzAJ`AF~AJ^Bb@B`@@@?b@BtADxAD`CDB?^@fA@j@?pA@tA?~BCzBEzBGzBI~AK`BK~@Ir@GB?p@GVA`CU`CYlDe@bCa@B?LCFAbCe@PCb@KjCi@fCk@hAYb@KPGNEb@KXKFAHCNEb@MhA]fBi@|Bw@|Ai@|By@xAi@dBs@xB{@xAm@`Bo@~BaAzDcB~FeCzDaBpAg@bBo@xAk@d@Ox@WbCy@bA]zAc@pA[j@O~A]`B]fBYdC]~BUbBM~AIbCGzAAfA?vABfABxAF`BHbAFbBN|AP`ANxAVbCd@n@Pn@P|@T`Bf@vAb@~Bx@~Ap@HDj@VXNLDr@\\ZPh@VTLxAx@rBnAvAz@fCfBLJLJJHFDJJJFRPRPRN~AzALJDDDB^\\lBnB`DlDdAnAj@r@fAvAbAvAfA~ALPBDn@bAl@`Aj@~@j@dAf@z@h@dAXh@|@hBf@fAVf@nAxCXp@t@hBj@`BZ~@f@rAd@vAZ`ARn@Vz@BHBJZfANh@Lf@p@jCDRJ^b@dBXpAp@dDl@bDDTBNd@nCRnAt@rFVxBf@|E@J?BDb@@NDb@XbDd@lHRtEJzC?NDlAJ|H@rB?X@~AAx@?R?|@AfAAzA?^A^ItEElAGrBEvAKfBMhCCd@ALI|AMnBYpDm@nHa@rEMjAY|CKbASnBO|Aa@nEY~CGx@MxAEl@Gl@El@IzAEn@KjBEfAGbBAn@An@An@Al@Al@?xA?p@?n@@l@?d@@L?f@@P@^@p@Bl@Bl@Bl@Bl@D|@PzBL~AFl@J`AHl@NpAj@pDb@xBVrAFRNl@V`Ad@fBh@`Bd@rAd@rAf@lAl@rAn@tAn@jAXh@Tb@@BFJZf@FJT^DFDDPVLTRVl@v@RX\\`@PRb@h@XZ`BzANLr@n@l@d@nAz@f@\\`Al@f@Xd@TjAf@tAh@z@X`@Lv@TRHRDZHn@JJ@b@HbBRbAH`ADv@Bt@?j@?`@Af@Af@ANATAn@EpBMPAXC^EvAOFAJA`AK~Fw@t@Kh@I`AKZEl@Id@Ej@Gj@GTAl@ELA^CHARA^Ad@A`@Ax@C`@?^?ZAbA@b@@D?J?P@ZB`@@V@ZBzBRn@H^DF@v@Jf@Jv@L^H^HPFj@L~@Vf@Pp@RZL^Ld@PbA`@\\Nr@Xb@Rp@Xd@Rn@XNFb@Rf@RTJbBt@NFXLb@R|B`ArD~ADBh@RRJFBj@T`@Nb@Pb@PZJr@VNFl@RFBNFHB|@X\\LXJ`@Lp@Rl@R`@Jb@L^JXHv@R~@Tj@NfAV\\Hb@Hj@LHBz@P^F~@PPBf@Hh@HVD\\F`ANvARfFj@`AH`AHx@FJ@b@B~BL|@F`ADx@Bn@B`@?l@@l@@T?`@@dE@\\AR?p@Ap@?j@Af@An@ChAC`AC~@C~@C~@E|@Eh@C|@E`@C^AXCJ?j@Ep@C~@GrH_@`AE^A^AfAE`ACt@ChACj@?`AA|@Az@@`@?j@@R?`CFL?r@B|@DfAF\\BdAH~@JhALpANb@FZB~@NbBXZFbAR|@Rr@PLB|@T|@T^Jb@LRHj@Nv@V`AZ|Af@fA^NFB?pG|B|@Zh@PZLXHd@PbBl@`Cv@x@Vf@Nz@Vb@JXH~@TPD`@HF@ZHB?z@RjARp@JlAPVB`AJ|@Jv@Dl@FR@\\@T@p@DnADhA@z@@xA?N?lA?d@Av@CLA~@Eb@Cd@CZCz@Gz@I\\E^Eh@Ex@Ob@GZGXEr@Mp@Kz@SbAU|@U|@Un@SxAc@v@YjAa@RI`@QBA|@_@t@]f@Uv@_@~@c@v@a@PKJGvAu@fCqAtCaBzEeC~BgAZOZMjCgA|@]FCnC}@~Ae@lCq@`B]b@IfASpAS`D_@JAZE^CvBMRAzAGz@A`@Af@AH?f@?n@?X?f@?rCHfCJt@FF?^Bj@Dj@DzALhBNvAJ^B|@HXFfBNpAHX@V?j@?j@@t@Ar@CfAGl@EfAGh@GjAOz@Mr@Ox@QnBc@r@QHCb@K`@Mb@KdCo@t@Qn@OFCz@UjAYvA]~Bo@n@ORGp@Oz@UhBc@dCm@^G^Ix@Sp@Q\\Kh@O`AYl@OtAa@z@SdAW^K@?jBa@~@QdAS~@QzASrAOf@E`BM|AGnACt@ChA?dA@tABP@H@z@BdAHF?x@F|APPB`ALbAPD?~@Rp@LRFJBv@PRFPDNDdAZVHf@Nv@X`@N@@^NXJh@Tb@R|At@j@Z@@RJ|@d@hAr@DB|@l@|AfA`BnARNJJl@d@f@b@rBhB`Av@v@v@@@v@n@nAfApB~Ap@h@~@v@NLh@`@VTv@l@t@l@x@n@l@f@`Av@z@n@ZTZV^Xt@h@ZTx@l@\\T^VXRz@l@^X\\TlAx@f@\\rAv@`Ah@nAr@\\Rd@VTL`@T`@Rt@`@`@Rf@Vl@Z`@R`Ab@t@^^NjBx@xAn@lAd@`C~@x@ZbA\\~@ZvBp@d@Nv@Vb@L`@L\\HXH\\HfAX^L\\Hn@Nl@N~A^bARrAVh@J`@H~@N^HrARpARp@HRBdANdALl@F|@HlALvAJx@Fn@F|@F~AHjBHN@hDJfABz@BbA?hB@bB@tB@`B?lBATA`@?bAAX?n@AnAA@?~@Cj@?hACfAArACT?lACbACtAARArBGvBG`CIhACj@A^AlBGPAb@A`CIbBEzDKP?tBGnCGl@AN?|@A~ACzB?r@?F?F?vDAF?hEDvDJfBDlAHhBPdE^VB`BLTDZHx@Lh@LlB`@h@Lp@NTFb@Hx@VrA`@XHn@T~Aj@|@^zB~@xAr@z@b@^PdB`AjAn@HDDBjAr@LJjAt@|@j@NJ|AfAlA~@JFRN?@^V\\X@?z@t@@?\\XRPHH@?z@t@JHpAjApApAt@t@t@v@t@z@JJ`AhA`@b@vAlBX\\\\d@p@z@fA~AX`@PVt@hAf@x@BBn@dAj@~@RZd@z@^n@Tb@Vd@l@hALVDHR\\R`@Vj@DJNXRd@JVZn@Xl@Vj@n@|A`A`Cv@pBp@fBr@vB|@bCj@`Br@|Bd@~Ab@xADNPp@DNj@vBj@`C^dBp@zCX|Af@jCTrADP`@jCTtAXfBXvBX~BXpCTrB\\hDB^LrARfCH~@TlDP`D?JJtBHxBLrDDdBBxA@~A@t@@d@@nA@d@?fA@vB?r@?t@An@?V?|B?JAt@C~BEjCGdCE`BIlCE|A?BGvAOnDWrGYxGQbEKpCKjCKdCKhCCt@Ct@A`@IdCIpCIhCGvBWhNOzKCzCAt@E`K?dCA~D?pC@xD@~A@lC@tABxDD~DB`DTpPHvEFzDBxABvA@r@@LBnBB`BDlCFxCDxC?LD|CNjJ?RDnCBvBBjC@pB@bC?dB?jCAtBA|ACfBCpACxAGdCI|BMrCIrACn@G~@QfCS`CQjBE`@ANIp@I|@YbCS|AM~@ObA_@bCm@rDSbAMn@[bB[xAADOn@GZEPUbA]rA[nAo@zB_@rAKZUv@o@pBe@tAo@jBeAtCcArCuBxFMZCHGPmAbDi@vAe@nAa@jAgA|Ca@lAq@vBc@vAOd@Md@_@vAi@tBYlAUbAELAJMh@CL[|Ak@`D_@zBU~AQvAUlBCTYdCUrCS`CG|@IhAKzAOxCKbCIdBGpAMvDGjBK`C?@Y|HCx@MzDSfFG|AGzB]hI[lJCr@C|@GbBCXEhBGhBM`DSnFO`ECj@M~CMnCG~@En@?HEd@APG`AGbAShCKtAYlCOtAe@tDSxAKh@Ij@a@`CY~AUhAADi@dCOr@I^U|@GRGZSt@_AjDgA~D[dA[fAwGxU_CdIaB`GuBpHuBnHENk@tBQp@a@dBo@jC[|AEPSbA_AlFWlB]rC]jDc@|GQdECl@?XIlDEfDApA?nBApLAfFAvGCdGAj@?b@?pAOjOAv@At@An@C|A?@CjA_@~LAXM|CEp@Er@Cr@Ej@a@rGALYvDUrCKz@ADGt@u@rGq@pFSzAOlAO|@UtAw@fF{@bFYxAs@|DsAhHgAzFy@fEk@lCiBhJUpAOx@ER[|Aw@|De@bCAFUfAWzAWzAIj@QrAAJMzAK~@Ev@ANU|EGdCAp@?\\BtE@NFfC@ZBh@@HFpA@?F~@JnA@JLvAHj@Db@DVBP@JDRBRPjAXtAZ|AZpAl@vBPh@Pf@Nf@Ph@`A`CTh@DLh@hAbApBVd@fAlB@Bb@t@hAnBrCbFFJdEnHb@r@Vd@Xd@n@fA@BrA|B`BvCr@nALPvBbEjBrDv@bBl@pABDR`@Rd@@BxArDd@jAj@zAfAbDzAfF@@bAxD~@`E~@xEjAzGx@bGVrBNlAFr@Hn@RfC?BL`B@FFjA@DBd@RrCDfA@N?HJdCBv@H~C@d@?LF|F?zB?L?x@?b@AVAn@?B?n@?BAbA?ZABAn@?f@AJAd@?NCd@?LANKvCM~CEl@O~BEj@El@AJG|@GdACVAZWbC[nCa@~CSvAStAMt@CXIn@Mt@aAjF}ArH_@bBADMf@YnAENa@bBuApFcDnL}@~CmAdEMb@YdAoAhEm@tByBfIqAzFu@jDEZ{@pFk@pEE`@E`@M|AEr@Gt@IxAW`FEjACtCCtA?j@?x@@r@@n@B|BDjBFjBHbB@NJlBFr@Fx@RtBHv@VlBR|A`@fCX`Bt@hDT`AV~@Rv@h@hB^nAx@|Bv@rBn@vAh@jAx@bBbAfB`A|A^l@n@`Ar@fAhAlBNVh@v@dA~AVb@l@dA`AhBf@`A~@nBf@fAP`@t@fBhAzCN`@N`@b@rAfAlDfA~DH^Ld@Lb@j@jCXnAF\\\\lBDPBPRfAd@bDL`Ar@jFTlBjAlKFh@t@pGr@nFt@~Ep@~Dr@|Dv@xD|@xDHZR|@`BpGpAlEZbAr@zB~AvEdApC`B`Ev@dB^|@xAxCxBlEdApBvA~Bn@fAdA`B|A~BZd@\\d@NTfAxAvBnCb@b@zCfDnArAt@v@lAjArAjApAlArAfArAdArAfAtAfAnAbAjAdAd@^p@p@l@j@fAhApAxAv@dAfAzAn@~@dAdBj@fAh@dAh@hAd@hAv@zBp@xB`@rAf@xBb@tBHf@Hd@Jf@h@pDh@~DX`C\\fDVhCVbCVhCXnCXbC^pCLfANdAj@fEh@~DTxAb@dCb@bCp@jDZtAp@`DNj@Ll@ZvA\\tAZpAZrA\\rA^vAZpAZrAHZBL@@BJHXh@|BPn@\\tAj@|BZpAp@fDBJVjAPdABNVxARrAJn@@HJp@F`@n@`FLlAJdAHdADp@LvBBd@Dz@B`@LzD@\\DtA@h@@d@BdAD|@Br@HtBHpBDl@@LZrEV|CJ|@T|BNzA@Pb@xD\\tDLpALdBHbBFdCB|C@j@?f@?FGhDKrCCn@OjCKhAa@xCc@zCSjAMn@G\\IZOr@Kd@gBvHWjAI^U`AKx@EPOpAOrAKjAMpAIpAItAGfAGxACf@CZAJA~@AdA?|A@P?R?t@@X@t@Bd@@^@^Dx@@\\Dn@Dl@Dn@B`@Bb@NxALjADZ@JHl@T~AHf@Hj@Fd@Jn@RbB^zCTrBHfAFr@L~BJ~BDjB?P@`A@J?tA?H?^?v@AbA?b@CbACdAAr@A`@G|AE~AKvDCtAAz@AtA?r@?lAB`ABnAFfBBp@Dn@JvALzANtA@FPvALt@D\\DRRfATjA?@H\\Px@XfATv@Nj@^hAt@tBh@pA\\t@?@l@rAl@pAzAdDx@lBd@lA@Bf@xA\\fAZhAb@|Ah@|BXvAVxALr@XjBHp@Hp@@LLfAH`AH|@HbARbCPzBNvAJhANnARtAL`APbAXvA\\~AT|@Lf@Nj@Lb@J\\JXFPRj@FRj@tAZv@\\v@pAfCfAlBfA~AjAvAnArAXVv@p@j@b@d@^b@Xr@b@|@f@v@`@xAp@|Aj@dA\\lA`@l@PrA`@rA`@p@VrAl@h@T`Ah@d@Zt@f@p@b@dA|@l@f@t@t@XX`@d@b@l@h@t@p@`Aj@~@Zf@Td@Zl@`@x@Rd@Pb@\\|@^bA\\bA^pAXhAZlAR|@Ln@P~@b@pCVpBNvANtARpBN~ALnAD`@?@@JFn@N~APbBRhBR`BPpAVfBZlBNr@Jj@@B\\fBLf@H`@DLNn@@BNp@ZhAV~@^jATr@BJb@jA?@Rh@Pb@@FTh@JTp@bBBBTb@P^^t@\\r@`@v@`@p@T`@LTHNb@p@NTv@hAv@fAp@x@`@f@f@j@lApAhAhAj@f@n@h@|@r@fAv@`An@v@d@pAx@|CdB`Ah@bAj@fAp@j@\\z@j@x@h@`Ar@bAr@pAdAb@ZjAbAx@r@bCzBXZb@`@zB~BhAnAhApAz@dAbApAx@fA|@jAdAzAz@rAr@hALPLRJPFHJPJPLT@@BDPZHNFJLTDJFHT`@LTNVVd@d@z@\\dAP\\`@v@`ArBZp@lAnC^~@Xr@~AhEvB~Fb@xA?@Pl@H`@Jh@Lt@Hh@Hl@Df@Dj@B\\@`@@r@@RAZ?X?HALAZAZC^Id@Kp@Kb@ERGTIVKZGLGPMXILIPKNKPW^UVMNiA`A_@\\SN[P]N[Pg@TA?w@\\e@Pa@LSHMFQRe@RoAh@g@Vg@Ro@\\SLA@KFOJGD[RUNC@UPgBlAy@l@cAt@iAx@s@f@y@l@iAx@GF_CdBaDbCw@l@mGpESPUPOJOLeDfC_@ZWRg@d@KFe@b@[XMLIFqBpBwA|AaBnBs@`AGHUZGFs@`AeBdCKPOTILW`@oApBUZ{DpGcHlLgCbECFEFEHuDjG]h@OVo@`AQXABEF[f@OR[f@o@dA{@tAo@bAo@dAGHCDi@bA]j@EF_@n@e@l@ONUVY\\URa@^OL[VYT[RSLa@Xa@Xe@\\QNONQPOPQRMRKNYf@Q`@EJGLKVKXIXMb@AFAHIZAJEREXE\\C^Gx@Ep@C`@C|@ANEfBQnDAf@A~@Cf@Ab@?h@Cd@KfBAJAJ?JAX?p@@`A?Z?J@H@FQDEHi@^CBGDqDjCoDjCeG~D}@n@yIvFmA|@[P_BdAKFwBzAc@XeBlAsA|@KJCBIRK`@KJy@b@iAj@w@\\uB~@q@ZWLu@\\sCnAqBz@MFcAb@KFaEdBaAb@}D|AC@kDbBMFaCdAkBl@g@@GOEGCCKIwAoA[[OSOQSa@s@qBeAuDy@mDMKIESIc@GwBUOAICMCA?IC_@z@]bAa@l@ITKRCHCNi@~FO|AC|@FRb@jAh@tAl@jB';

  readonly dialog = inject(MatDialog);

  trip: TripDto = {
    id: 0,
    name: '',
    startDate: new Date(),
    endDate: new Date(),
    owner: { name: null, id: -1, email: null },
    isOwner: false,
  };

  openTripNote = false;
  tripNoteExists = false;
  tripNotePreview = '';
  locations: LocationDto[];
  tripId: number;
  shouldRecenter: boolean = true;
  invisibleLocations: LocationVisibilityDto[] = [];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private trips: TripService,
    private toastr: ToastrService,
    private locationService: LocationService,
    private transportationService: TransportationService,
    private modalService: NgbModal,
    private documentsService: DocumentsService,
    private errorHandler: HttpErrorHandler,
    private readonly websocketService: TripNotificationService,
  ) {}

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
    this.websocketService.disconnect();
  }

  ngOnInit() {
    this.tripId = this.route.snapshot.params['id'];
    this.fetchTrips();
    this.loadTripLocations(true);
    this.loadAllTransportations();

    this.subscription = this.websocketService
      .subscribeToTrip(this.tripId)
      .subscribe(notification => {
        this.handleTripNotification(notification);
      });

    this.trips.receiveNote(this.tripId).subscribe({
      next: value => {
        this.tripNoteExists = value.content !== null;
        this.tripNotePreview = value.content;
      },
      error: err => {
        this.tripNoteExists = false;
      },
    });
  }

  fetchTrips() {
    this.trips.getTripById(this.tripId).subscribe({
      next: trip => {
        this.trip = trip;
      },
      error: err => {
        this.toastr.error(err.error.message, `Fetching trip failed ${err.error.title}`);
        this.router.navigate(['/trips/list']);
      },
    });
  }

  loadTripLocations(shouldRecenter: boolean) {
    this.trips.getLocations(this.tripId).subscribe({
      next: locations => {
        this.locations = locations;
        this.shouldRecenter = shouldRecenter;
        this.placeLocations = this.extractPlaceLocations(locations);
        this.updateVisibilityWhenAllLocationsLoaded();
      },
      error: error => {
        this.errorHandler.handleError('Loading locations failed', error);
      },
    });
  }

  loadAllTransportations() {
    if (!this.tripId) return;

    this.transportationService.getTransportationsByTripId(this.tripId).subscribe({
      next: transportations => {
        this.allTransportations = transportations;
      },
      error: error => {
        this.errorHandler.handleError('Loading transportations failed', error);
      },
    });
  }

  private extractPlaceLocations(locations: LocationDto[]): LocationDto[] {
    const allPlaceLocations: LocationDto[] = [];

    const extractPlaces = (locations: LocationDto[]) => {
      locations.forEach(location => {
        if (location.type === 'PLACE') {
          allPlaceLocations.push(location);
        }
        if (location.children && location.children.length > 0) {
          extractPlaces(location.children);
        }
      });
    };

    extractPlaces(locations);
    return allPlaceLocations;
  }

  createLocation(
    mouseEvent: google.maps.MapMouseEvent,
    startDate: Date,
    endDate: Date,
    locationName: string,
  ) {
    const locationObservable = this.locationService.createLocation(
      mouseEvent,
      this.trip.id,
      startDate,
      endDate,
      locationName,
    );

    if (locationObservable) {
      locationObservable.subscribe({
        next: location => {
          this.loadTripLocations(false);
        },
        error: error => {
          this.errorHandler.handleError('Creating location failed', error);
          console.error('Error creating location:', error);
        },
      });
    }
  }

  toggleModal() {
    if (this.isModalOpen) {
      this.container.clear();
      this.modalRef = null;
    } else {
      this.modalRef = this.container.createComponent(TripUpdateComponent);
      this.modalRef.instance.loadedFromDetails = true;
      this.modalRef.instance.close?.subscribe(() => this.toggleModal());
      this.modalRef.instance.updateTrip?.subscribe(() => {
        this.fetchTrips();
        this.isModalOpen = false;
        this.container.clear();
        this.modalRef = null;
      });
    }
    this.isModalOpen = !this.isModalOpen;
  }

  /** Dragging Logic Section **/
  isDragging = false;
  offsetX = 0;
  offsetY = 0;
  position = { x: 100, y: 100 };

  onMouseDown(event: MouseEvent): void {
    this.isDragging = true;
    this.offsetX = event.clientX - this.position.x;
    this.offsetY = event.clientY - this.position.y;
  }

  onMouseMove(event: MouseEvent): void {
    if (this.isDragging) {
      this.position.x = event.clientX - this.offsetX;
      this.position.y = event.clientY - this.offsetY;
    }
  }

  onMouseUp(): void {
    this.isDragging = false;
  }

  get styles() {
    return {
      left: `${this.position.x}px`,
      top: `${this.position.y}px`,
    };
  }

  @ViewChild('tripNoteContainer', { read: ViewContainerRef, static: true })
  tripNoteContainer!: ViewContainerRef;

  openNoteView = (openOnly: boolean = false, openEdit: boolean = false) => {
    if (!openOnly) {
      this.openTripNote = !this.openTripNote;
    } else {
      this.openTripNote = true;
      this.tripNoteContainer.clear();
    }
    if (!this.openTripNote) {
      this.tripNoteContainer.clear();
    } else {
      const ref = this.tripNoteContainer.createComponent(NoteViewComponent);
      ref.instance.readOnly = this.tripNoteExists && !openEdit;
      ref.instance.name = 'Trip';
      ref.instance.noteParentId = this.trip.id;
      ref.instance.deleteNote = this.deleteNote;
      ref.instance.saveNote = (note: NoteDto) => {
        return this.trips.setNote(this.trip.id, note);
      };
      ref.instance.fetchNote = () => {
        return this.trips.receiveNote(this.trip.id);
      };
      ref.instance.close?.subscribe(() => this.openNoteView());
      ref.instance.updateNoteContent?.subscribe(content => this.passTripNotePreview(true, content));
      const rect = document.getElementById('trip-note-add').getBoundingClientRect();
      ref.instance.position = { x: rect.right + 10, y: rect.top };
    }
  };

  passTripNotePreview(exists, content) {
    this.tripNoteExists = exists && content !== null;
    this.tripNotePreview = content;
  }

  deleteNote = () => {
    console.log('Delete');
    const ref = this.modalService.open(DeleteConfirmationModalComponent);
    ref.componentInstance.message = 'Are you sure you want to delete the note of the Trip';

    ref.result.then(result => {
      if (result === 'delete') {
        this.trips.setNote(this.trip.id, { id: 0, content: null }).subscribe({
          next: value => {
            this.passTripNotePreview(false, null);
            if (this.openTripNote) {
              this.openNoteView();
            }
            this.toastr.success('Note was deleted successfully');
          },
          error: err => {
            this.errorHandler.handleError('Deleting note failed', err);
          },
        });
      }
    });
  };

  openDocumentsPopup() {
    this.dialog.open(DocumentsDialogComponent, {
      width: '500px',
      height: '600px',
      data: {
        uploadFunction: (file: File) =>
          this.documentsService.uploadDocumentToTrip(this.trip.id, file),
        downloadFunction: (file: string) =>
          this.documentsService.downloadDocumentFromTrip(this.trip.id, file),
        listFunction: () => this.documentsService.listDocumentsForTrip(this.trip.id),
        deleteFunction: (fileName: string) =>
          this.documentsService.deleteDocumentFromTrip(this.trip.id, fileName),
      },
    });
  }

  openUserManagementPopup() {
    this.dialog.open(UserManagementComponent, {
      width: '800px',
      height: '400px',
      data: {
        trip: this.trip,
      },
    });
  }

  handleCenterLocations(locations: LocationDto[]) {
    this.map.moveToPlaces(locations);
  }

  private handleTripNotification(notification: TripNotification) {
    if (notification.target === TripNotificationTarget.TRIP) {
      if (notification.type === TripNotificationType.UPDATE) {
        this.fetchTrips();
      }
      if (notification.type === TripNotificationType.DELETE) {
        this.toastr.info('Trip was deleted by owner');
        this.router.navigate(['/'], { replaceUrl: true });
      }
    }
    if (notification.target === TripNotificationTarget.LOCATION) {
      if (
        notification.type === TripNotificationType.UPDATE ||
        notification.type === TripNotificationType.CREATE ||
        notification.type === TripNotificationType.DELETE
      ) {
        this.loadTripLocations(false);
      }
    }
    if (notification.target === TripNotificationTarget.TRANSPORT) {
      this.loadAllTransportations();
    }
  }

  updateVisibilityWhenAllLocationsLoaded() {
    // This is used when the locations were loaded to purge outdated locations in the visibility-array
    // Additionally visibility-settings which say that an element should be visible are purged,
    // since at this point by default all elements are visible
    this.invisibleLocations = this.invisibleLocations.filter(
      visibilityElement =>
        !visibilityElement.visibility &&
        this.placeLocations.find(loc => visibilityElement.location.id === loc.id),
    );
    this.onVisibilityChange();
  }

  onVisibilityChange() {
    let forcedInvisibleByParent = [];
    for (let visibility of this.invisibleLocations) {
      if (visibility.location.type === LocationType.CITY) {
        for (let place of visibility.location.children) {
          if (!visibility.visibility) {
            //City is invisible -> Child also becomes invisible, while not loosing its invisible status
            forcedInvisibleByParent.push(place.id);
            this.updatePlaceLocationsByVisibility({ visibility: false, location: place });
          } else {
            if (!this.invisibleLocations.find(location => location.location.id === place.id)) {
              //City is visible, child is unknown -> Child becomes visible
              this.updatePlaceLocationsByVisibility({ visibility: true, location: place });
            }
            //City is visible, child has its own visibility-status -> Child takes its own visibility-status
          }
        }
      } else {
        if (!forcedInvisibleByParent.includes(visibility.location.id)) {
          this.updatePlaceLocationsByVisibility(visibility);
        }
      }
    }
  }

  private updatePlaceLocationsByVisibility(place: LocationVisibilityDto) {
    if (place.visibility) {
      if (!this.placeLocations.find(location => location.id === place.location.id)) {
        //Used to trigger update in map component
        this.placeLocations = this.placeLocations.concat([place.location]);
      }
    } else {
      if (this.placeLocations.find(location => location.id === place.location.id)) {
        this.placeLocations.splice(
          this.placeLocations.findIndex(location => location.id === place.location.id),
          1,
        );
        //Used to trigger update in map component
        this.placeLocations = [...this.placeLocations];
      }
    }
  }

  protected readonly DateFormat = DateFormat;
  protected readonly Date = Date;
}
