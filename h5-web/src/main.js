import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
  Button,
  NavBar,
  Tabbar,
  TabbarItem,
  Search,
  Card,
  Tag,
  CountDown,
  ActionSheet,
  Form,
  Field,
  CellGroup,
  Popup,
  Dialog,
  Toast,
  List,
  PullRefresh,
  Empty,
  Avatar,
  Icon,
  Cell,
  Loading,
  Image as VanImage,
  Radio,
  RadioGroup,
  Checkbox,
  CheckboxGroup,
  TreeSelect,
  Steps,
  Step
} from 'vant'
import 'vant/lib/index.css'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(Button)
app.use(NavBar)
app.use(Tabbar)
app.use(TabbarItem)
app.use(Search)
app.use(Card)
app.use(Tag)
app.use(CountDown)
app.use(ActionSheet)
app.use(Form)
app.use(Field)
app.use(CellGroup)
app.use(Popup)
app.use(Dialog)
app.use(Toast)
app.use(List)
app.use(PullRefresh)
app.use(Empty)
app.use(Avatar)
app.use(Icon)
app.use(Cell)
app.use(Loading)
app.use(VanImage)
app.use(Radio)
app.use(RadioGroup)
app.use(Checkbox)
app.use(CheckboxGroup)
app.use(TreeSelect)
app.use(Steps)
app.use(Step)

app.mount('#app')
