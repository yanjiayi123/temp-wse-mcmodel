// 新建项目时的模板文件

export const templates: { [key: string]: Array<[string, string]> } = {
    '1': [], // 空模板
    '2': [['Camera.sysml', '// The template is from \n' +
    '// \'https://github.com/Systems-Modeling/SysML-v2-Release/tree/master/sysml/src/examples/Camera%20Example\'\n' +
    'part def Camera {\n\tprivate import PictureTaking::*;\n\t\n' +
    '\tperform action takePicture[*] :> PictureTaking::takePicture;\n\t\n\tpart focusingSubsystem {\n' +
    '\t\tperform takePicture.focus;\n\t}\n\t\n\tpart imagingSubsystem {\n\t\tperform takePicture.shoot;\n\t}\n' +
    '\t\n}'], ['PictureTaking.sysml', '// The template is from \n' +
    '// \'https://github.com/Systems-Modeling/SysML-v2-Release/tree/master/sysml/src/examples/Camera%20Example\'\n' +
    'package PictureTaking {\n\tpart def Exposure;\n\t\n' +
    '\taction def Focus { out xrsl: Exposure; }\n\taction def Shoot { in xsf: Exposure; }\t\n\t\t\n' +
    '\taction takePicture {\t\t\n\t\taction focus: Focus[1];\n\t\tflow focus.xrsl to shoot.xsf;\n' +
    '\t\taction shoot: Shoot[1];\n\t}\n}']], // 相机模板
}