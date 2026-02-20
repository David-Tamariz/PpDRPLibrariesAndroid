package com.globalpayments.ppcommands

object CMD {
    //Command def
    val FLOW_T = "T"
    val FLOW_H = "H"
    val LEN_FIX = "FIX"
    val LEN_VAR = "VAR"
    val LEN_TLV = "TLV"
    val FLD_TYPE_HEX = "HEX"
    val FLD_TYPE_ASC = "ASC"
    val FLD_TYPE_NUM = "NUM"

    //Errors
    val ERR_00 = "00" //Operation successful
    val ERR_01 = "01" //Invalid command code
    val ERR_02 = "02" //Invalid data format
    val ERR_03 = "03" //Response has more packets
    val ERR_04 = "04" //Previous step missing
    val ERR_05 = "05" //INVALID_CONFIG
    val ERR_06 = "06" //TIMEOUT
    val ERR_07 = "07" //TIMER_ERROR
    val ERR_08 = "08" //CANCELLED
    val ERR_09 = "09" //COMM_FAILURE
    val ERR_10 = "10" //CHIP_RDR_FAILURE
    val ERR_11 = "11" //KEY MISSING
    val ERR_12 = "12" //CRC ERROR
    val ERR_13 = "13" //CHECK VALUE ERROR
    val ERR_14 = "14" //EMPTY TABLE
    val ERR_20 = "20" //USE_CHIP_READER
    val ERR_21 = "21" //USE_MAG_STRIPE
    val ERR_22 = "22" //CHIP_ERROR
    val ERR_23 = "23" //CARD_REMOVED
    val ERR_24 = "24" //CARD_BLOCKED
    val ERR_25 = "25" //CARD_NOT_SUPPORTED
    val ERR_26 = "26" //INVALID_APP
    val ERR_27 = "27" //DO_ABSENT
    val ERR_28 = "28" //DO_REPEAT
    val ERR_29 = "29" //INVALID_PIN
    val ERR_30 = "30" //PIN_LAST_CHANCE
    val ERR_31 = "31" //PIN_RETRYLIMIT
    val ERR_32 = "32" //TLVCOLLECTION_FULL
    val ERR_33 = "33" //TLVFORMAT
    val ERR_34 = "34" //INVALID_PDOL
    val ERR_35 = "35" //INVALID_CDOL
    val ERR_36 = "36" //INVALID_TDOL
    val ERR_37 = "37" //INVALID_DDOL
    val ERR_38 = "38" //INVALID_SDOL
    val ERR_39 = "39" //AID_LIST_FULL
    val ERR_40 = "40" //PSE_NOT_FOUND
    val ERR_41 = "41" //ICC_DATA_MISSING
    val ERR_42 = "42" //CANDIDATELIST_EMPTY
    val ERR_43 = "43" //APDU_FORMAT
    val ERR_44 = "44" //HASH_FAILED
    val ERR_45 = "45" //BAD_TRACK2
    val ERR_46 = "46" //CERTIFICATE_EXPIRED
    val ERR_47 = "47" //DIFF_AVN_ERR
    val ERR_48 = "48" //SERVICE_NOT_ALLOWED
    val ERR_49 = "49" //APP_NOTYET_EFFECTIVE
    val ERR_50 = "50" //APP_EXPIRED
    val ERR_51 = "51" //LOWER_LMT_EXCEED
    val ERR_52 = "52" //UPPER_LMT_EXCEED
    val ERR_53 = "53" //CVM_FAILED
    val ERR_54 = "54" //UNRECOGNIZED_CVM
    val ERR_55 = "55" //BAD_DATA_FORMAT
    val ERR_56 = "56" //BAD_HASHALGO
    val ERR_57 = "57" //BAD_IPKALGO
    val ERR_58 = "58" //INVALID_LENGTH
    val ERR_59 = "59" //TAG_NOTFOUND
    val ERR_60 = "60" //INVALID_OFFSET
    val ERR_61 = "61" //BAD_COMMAND
    val ERR_62 = "62" //TAG_ALREADY_PRESENT
    val ERR_63 = "63" //READ_RECORD_FAILED
    val ERR_64 = "64" //EXPLICIT_SELEC_REQD
    val ERR_65 = "65" //COND_NOT_SATISFIED
    val ERR_66 = "66" //CSN_FAILURE
    val ERR_67 = "67" //BAD_SLOT
    val ERR_68 = "68" //BAD_LEN
    val ERR_69 = "69" //NO_MEM
    val ERR_70 = "70" //CAPK_ERROR
    val ERR_71 = "71" //PIN_CONFIG_ERR
    val ERR_72 = "72" //EST_TAB_ERR
    val ERR_73 = "73" //MVT_TAB_ERR
    val ERR_74 = "74" //SCRIPT_ERROR
    val ERR_75 = "75" //LOG_ERROR
    val ERR_76 = "76" //
    val ERR_77 = "77" //
    val ERR_78 = "78" //CARD_INSERTED
    val ERR_79 = "79" //COMANDO INHABILITADO
    val ERR_97 = "97" //UNRECOG_RETURN
    val ERR_98 = "98" //UNEXPECTED_RETURN
    val ERR_99 = "99" //FAIL

    //Administrativos
    //val CA0 = "CA0"     //Descartado por completo
    val CA1 = "CA1"
    //val CA2 = "CA2"     //Este ya no se usaría
    //val CA5 = "CA5"     //fuera de alcance
    //val CA6 = "CA6"     //fuera de alcance
    val CA8 = "CA8"

    //Transaccionales
    val CC0 = "CC0"
    val CC1 = "CC1"
    //val CC4 = "CC4"     //Este ya no se usaría

    //Transaccionales Alternos
    //val C4A = "C4A"
    //val C4B = "C4B"
    //val C4C = "C4C"
    //val C4D = "C4D"
    //val C4E = "C4E"
    //val C4F = "C4F"

    //Captura de firma  //Estos comandos ya no se usarían
    //val S30 = "S30"
    //val S31 = "S31"

    //Encuesta          //fuera del alcance
    //val P30 = "P30"

    //Informacion comercio
    //val CP0 = "CP0"

    //PIN Soriana       //fuera de alcance
    //val CP1 = "CP1"

    //Intercambio de imágenes
    val CF0 = "CF0"
    val CF1 = "CF1"
    //Intercambio de imágenes alternos
    val CFA = "CFA"
    val CFB = "CFB"

    //Command fields
    val FLD_CA1_CODRESP = "CODRESP"
    val FLD_CA8_TOKENES = "TOKENES"

    val FLD_CC0_TIMEOUT = "TIMEOUT"
    val FLD_CC0_CODRESP = "CODRESP"
    val FLD_CC0_PAN = "PAN"
    val FLD_CC0_BLOCK_ID = "BLOCK_ID"

    val FLD_CC1_TIMEOUT = "TIMEOUT"
    val FLD_CC1_DATE = "DATE"
    val FLD_CC1_TIME = "TIME"
    val FLD_CC1_TRANSCODE = "TRANSCODE"
    val FLD_CC1_AMOUNT = "AMOUNT"
    val FLD_CC1_CASHBACK = "CASHBACK"
    val FLD_CC1_CURRCODE = "CURRCODE"
    val FLD_CC1_PLAN = "PLAN"
    val FLC_CC1_NUMPAGOS = "NUMPAGOS"
    val FLD_CC1_FLAGCVV_4DBC = "FLAGCVV_4DBC"
    val FLD_CC1_FLAG_EXPDATE = "FLAG_EXPDATE"
    val FLD_CC1_TICKET_NUMBER = "TICKET_NUMBER"
    val FLD_CC1_ID_TRANSACTION = "ID_TRANSACTION"
    val FLD_CC1_BLOCK_ID = "BLOCK_ID"
    val FLD_CC1_ID_BODEGA = "ID_BODEGA"
    val FLD_CC1_ID_POS = "ID_POS"
    val FLD_CC1_CODRESP = "CODRESP"
    val FLD_CC1_TRANSCODE_T = "TRANSCODE_T"
    val FLD_CC1_TOKENRP = "TOKENRP"

    val FLD_CF0_EXIST_FLAG = "EXIST_FLAG"
    val FLD_CF0_FILE_LEN = "FILE_LEN"
    val FLD_CF1_DATA_FLAG = "DATA_FLAG"
    val FLD_CF1_DATA_PERCENT = "DATA_PERCENT"
    val FLD_CF1_DATA_LEN = "DATA_LEN"
    val FLD_CF1_DATA = "DATA"
    val FLD_CF1_CRC32 = "CRC32"
    val FLD_CF1_RESPONSECODE = "RESPONSECODE"

}