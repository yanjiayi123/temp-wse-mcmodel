package Usage {
    part def Model;

    part def ModelEnsemble{
        part models : Model[1..*];
    }
}